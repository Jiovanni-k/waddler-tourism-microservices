package org.example.rest.contact;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.notification.EmailService;
import org.example.rest.security.user.UserRepository;
import org.example.rest.security.user.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContactServiceImpl implements ContactService {

    private static final Logger log = LoggerFactory.getLogger(ContactServiceImpl.class);

    private final ContactRepository repository;
    private final ContactMapper mapper;
    private final EmailService emailService;
    private final UserRepository userRepository;

    @Override
    public ContactResponseDto.UserView submit(ContactRequestDto dto, Long userId) {
        Contact contact = mapper.toEntity(dto);

        if (userId != null) {
            userRepository.findById(userId).ifPresent(user -> {
                contact.setUserId(userId);
                contact.setSenderName(user.getFirstName() + " " + user.getLastName());
                contact.setSenderEmail(user.getEmail());
            });
        } else {
            if (dto.getSenderName() == null || dto.getSenderName().isBlank())
                throw new IllegalArgumentException("Name is required for guest submissions");
            if (dto.getSenderEmail() == null || dto.getSenderEmail().isBlank())
                throw new IllegalArgumentException("Email is required for guest submissions");
        }

        Contact saved = repository.save(contact);
        log.info("Contact submitted: id={}, category={}, from={}",
                saved.getId(), saved.getCategory(), saved.getSenderEmail());

        try {
            emailService.sendContactConfirmation(saved.getSenderEmail(), saved.getSenderName(), saved);
        } catch (Exception e) {
            log.warn("Contact confirmation email could not be sent — {}", e.getMessage());
        }

        userRepository.findAllByRole(UserRole.ADMIN).forEach(admin -> {
            try {
                emailService.sendContactNotificationToAdmin(admin.getEmail(), admin.getFirstName(), saved);
            } catch (Exception e) {
                log.warn("Contact notification to admin could not be sent — {}", e.getMessage());
            }
        });

        return mapper.toUserView(saved);
    }

    @Override
    public ContactResponseDto.AdminView getById(Long id) {
        return mapper.toAdminView(repository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id)));
    }

    @Override
    public PagedResponse<ContactResponseDto.AdminView> list(ContactStatus status,
                                                            ContactPriority priority,
                                                            ContactCategory category,
                                                            Pageable pageable) {
        Specification<Contact> spec = Specification
                .where(ContactSpecification.hasStatus(status))
                .and(ContactSpecification.hasPriority(priority))
                .and(ContactSpecification.hasCategory(category));

        Page<Contact> page = repository.findAll(spec, pageable);

        return new PagedResponse<>(
                page.map(mapper::toAdminView).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    public List<ContactResponseDto.UserView> getByUserId(Long userId) {
        return repository.findByUserId(userId)
                .stream().map(mapper::toUserView).toList();
    }

    @Override
    public ContactResponseDto.AdminView update(Long id, ContactUpdateRequest request) {
        Contact contact = repository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));

        if (request.getStatus() != null) contact.setStatus(request.getStatus());
        if (request.getPriority() != null) contact.setPriority(request.getPriority());
        if (request.getAdminNotes() != null) contact.setAdminNotes(request.getAdminNotes());

        log.info("Contact id={} updated", id);
        return mapper.toAdminView(repository.save(contact));
    }

    @Override
    public ContactResponseDto.AdminView resolve(Long id, ContactResolveRequest request, Long resolvedByUserId) {
        Contact contact = repository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));

        if (contact.getStatus() == ContactStatus.RESOLVED
                || contact.getStatus() == ContactStatus.CLOSED)
            throw new IllegalArgumentException("Contact request is already " + contact.getStatus());

        contact.setStatus(ContactStatus.RESOLVED);
        contact.setResolutionMessage(request.getResolutionMessage());
        if (request.getAdminNotes() != null) contact.setAdminNotes(request.getAdminNotes());
        if (request.getPriority() != null) contact.setPriority(request.getPriority());
        contact.setResolvedBy(resolvedByUserId);
        contact.setResolvedAt(LocalDateTime.now());

        Contact saved = repository.save(contact);
        log.info("Contact id={} resolved by userId={}", id, resolvedByUserId);

        try {
            emailService.sendContactResolution(saved.getSenderEmail(), saved.getSenderName(), saved);
        } catch (Exception e) {
            log.warn("Contact resolution email could not be sent — {}", e.getMessage());
        }

        return mapper.toAdminView(saved);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id))
            throw new ContactNotFoundException(id);
        repository.deleteById(id);
        log.info("Contact id={} deleted", id);
    }
}