package com.automobileproject.eap.service.impl;

import com.automobileproject.eap.dto.request.*;
import com.automobileproject.eap.dto.response.*;
import com.automobileproject.eap.entity.*;
import com.automobileproject.eap.exception.DuplicateEntryException;
import com.automobileproject.eap.exception.EntryNotFoundException;
import com.automobileproject.eap.exception.ValidationException;
import com.automobileproject.eap.mapper.ServiceCategoryMapper;
import com.automobileproject.eap.mapper.ServiceMapper;
import com.automobileproject.eap.mapper.ShopMapper;
import com.automobileproject.eap.repo.*;
import com.automobileproject.eap.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShopServiceImpl implements ShopService {

    private final ShopRepo shopRepo;
    private final ShopPageRepo shopPageRepo;
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final ShopMapper shopMapper;
    private final EmailService emailService;
    private final ServiceRepo serviceRepo;
    private final ServiceMapper serviceMapper;
    private final ServiceCategoryRepo serviceCategoryRepo;
    private final ServiceCategoryMapper serviceCategoryMapper;
    private final ShopPageService shopPageService;
    private final UserService userService;

    @Override
    @Transactional
    public ShopResponseDTO registerShop(ShopRegistrationRequestDTO dto) {
        log.info("Registering new shop: {}", dto.getShopName());

        // Validate uniqueness
        if (userRepo.findByUsername(dto.getUsername()).isPresent()) {
            throw new DuplicateEntryException("Username already exists: " + dto.getUsername());
        }
        if (userRepo.findByEmail(dto.getEmail()).isPresent()) {
            throw new DuplicateEntryException("Email already registered: " + dto.getEmail());
        }

        // Generate slug from shop name
        String slug = generateSlug(dto.getShopName());

        // 1. Create shop owner user (without shop reference initially)
        User owner = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(ROLE_TYPES.SHOP_OWNER)
                .phoneNumber(dto.getPhoneNumber())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .emailVerified(false)
                .isActive(true)
                .build();

        User savedOwner = userRepo.save(owner);

        // 2. Create shop
        Shop shop = Shop.builder()
                .name(dto.getShopName())
                .slug(slug)
                .description(dto.getShopDescription())
                .address(dto.getShopAddress())
                .phoneNumber(dto.getShopPhoneNumber())
                .email(dto.getShopEmail())
                .subscriptionPlan(dto.getSubscriptionPlan())
                .status(SHOP_STATUS_TYPES.PENDING_APPROVAL)
                .owner(savedOwner)
                .build();

        Shop savedShop = shopRepo.save(shop);

        // 3. Link owner to shop
        savedOwner.setShop(savedShop);
        userRepo.save(savedOwner);

        // 4. Create default shop page
        ShopPage page = ShopPage.builder()
                .shop(savedShop)
                .heroTitle("Welcome to " + dto.getShopName())
                .heroSubtitle("Quality automotive service you can trust")
                .aboutText("We provide professional automotive services.")
                .servicesTitle("Our Services")
                .published(false)
                .build();
        shopPageRepo.save(page);

        // 5. Send verification email
        String verificationToken = UUID.randomUUID().toString();
        savedOwner.setVerificationToken(verificationToken);
        userRepo.save(savedOwner);

        try {
            emailService.sendVerificationEmail(savedOwner.getEmail(), verificationToken);
            log.info("Verification email sent to shop owner: {}", savedOwner.getEmail());
        } catch (Exception e) {
            log.error("Failed to send verification email to shop owner", e);
        }

        log.info("Shop registered successfully: {} (slug: {}, status: PENDING_APPROVAL)", savedShop.getName(), slug);
        return shopMapper.toResponseDTO(savedShop);
    }

    @Override
    @Transactional(readOnly = true)
    public ShopResponseDTO getShopById(UUID shopId) {
        Shop shop = shopRepo.findById(shopId)
                .orElseThrow(() -> new EntryNotFoundException("Shop not found with ID: " + shopId));
        return shopMapper.toResponseDTO(shop);
    }

    @Override
    @Transactional(readOnly = true)
    public ShopResponseDTO getShopBySlug(String slug) {
        Shop shop = shopRepo.findBySlug(slug)
                .orElseThrow(() -> new EntryNotFoundException("Shop not found with slug: " + slug));
        return shopMapper.toResponseDTO(shop);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShopResponseDTO> getAllShops() {
        return shopRepo.findAll().stream()
                .map(shopMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShopResponseDTO> getShopsByStatus(String status) {
        SHOP_STATUS_TYPES statusType = SHOP_STATUS_TYPES.valueOf(status.toUpperCase());
        return shopRepo.findByStatus(statusType).stream()
                .map(shopMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<ShopResponseDTO> searchShops(String searchText, String status, int page, int size) {
        String text = (searchText != null && !searchText.isBlank()) ? searchText.trim() : "";
        String statusStr = (status != null && !status.isBlank()) ? status.trim() : "";
        SHOP_STATUS_TYPES statusType = null;
        if (!statusStr.isEmpty()) {
            try {
                statusType = SHOP_STATUS_TYPES.valueOf(statusStr.toUpperCase());
            } catch (Exception ignored) {}
        }

        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size, org.springframework.data.domain.Sort.by("createdAt").descending());
        org.springframework.data.domain.Page<Shop> shopPage = shopRepo.searchShops(text, statusStr, statusType, pageable);
        long count = shopRepo.countSearchShops(text, statusStr, statusType);

        List<ShopResponseDTO> dtoList = shopPage.getContent().stream()
                .map(shopMapper::toResponseDTO)
                .toList();

        return PagedResponseDTO.<ShopResponseDTO>builder()
                .dataList(dtoList)
                .dataCount(count)
                .build();
    }

    private final NotificationService notificationService;

    @Override
    @Transactional
    public ShopResponseDTO approveShop(UUID shopId) {
        Shop shop = shopRepo.findById(shopId)
                .orElseThrow(() -> new EntryNotFoundException("Shop not found with ID: " + shopId));

        shop.setStatus(SHOP_STATUS_TYPES.ACTIVE);
        shop.setApprovedAt(LocalDateTime.now());
        Shop saved = shopRepo.save(shop);
        log.info("Shop approved and activated: {}", shop.getName());

        notificationService.sendToAdmins(saved.getId(), "SYSTEM_ALERT", saved.getId().toString(),
                "🎉 Your garage account '" + saved.getName() + "' has been APPROVED & ACTIVATED by SaaS Administration! All system features are now online.");

        return shopMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ShopResponseDTO activateShop(UUID shopId) {
        Shop shop = shopRepo.findById(shopId)
                .orElseThrow(() -> new EntryNotFoundException("Shop not found with ID: " + shopId));

        shop.setStatus(SHOP_STATUS_TYPES.ACTIVE);
        Shop saved = shopRepo.save(shop);
        log.info("Shop activated: {}", shop.getName());

        notificationService.sendToAdmins(saved.getId(), "SYSTEM_ALERT", saved.getId().toString(),
                "🟢 Your garage account '" + saved.getName() + "' has been ACTIVATED by SaaS Administration. Full system features are now online.");

        return shopMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ShopResponseDTO deactivateShop(UUID shopId) {
        Shop shop = shopRepo.findById(shopId)
                .orElseThrow(() -> new EntryNotFoundException("Shop not found with ID: " + shopId));

        shop.setStatus(SHOP_STATUS_TYPES.DEACTIVATED);
        Shop saved = shopRepo.save(shop);
        log.info("Shop deactivated: {}", shop.getName());

        notificationService.sendToAdmins(saved.getId(), "SYSTEM_ALERT", saved.getId().toString(),
                "⚠️ Your garage account '" + saved.getName() + "' has been DEACTIVATED by SaaS Administration. Operational features are temporarily locked.");

        return shopMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ShopResponseDTO suspendShop(UUID shopId) {
        Shop shop = shopRepo.findById(shopId)
                .orElseThrow(() -> new EntryNotFoundException("Shop not found with ID: " + shopId));

        shop.setStatus(SHOP_STATUS_TYPES.SUSPENDED);
        Shop saved = shopRepo.save(shop);
        log.info("Shop suspended: {}", shop.getName());

        notificationService.sendToAdmins(saved.getId(), "SYSTEM_ALERT", saved.getId().toString(),
                "⛔ Your garage account '" + saved.getName() + "' has been SUSPENDED by SaaS Administration. Operational features are temporarily locked.");

        return shopMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ShopResponseDTO upgradePlan(UUID shopId, String plan) {
        Shop shop = shopRepo.findById(shopId)
                .orElseThrow(() -> new EntryNotFoundException("Shop not found with ID: " + shopId));

        SUBSCRIPTION_PLAN_TYPES planType = SUBSCRIPTION_PLAN_TYPES.valueOf(plan.toUpperCase());
        shop.setSubscriptionPlan(planType);
        Shop saved = shopRepo.save(shop);
        log.info("Shop plan upgraded to {}: {}", planType, shop.getName());

        String planName = planType == SUBSCRIPTION_PLAN_TYPES.WORKSHOP ? "Annual Plan (LKR 14,999/yr)" : (planType == SUBSCRIPTION_PLAN_TYPES.NETWORK ? "Monthly Plan (LKR 1,499/mo)" : "14-Day Free Trial");
        notificationService.sendToAdmins(saved.getId(), "SYSTEM_ALERT", saved.getId().toString(),
                "💳 Your subscription plan for '" + saved.getName() + "' has been updated to " + planName + " by SaaS Administration.");

        return shopMapper.toResponseDTO(saved);
    }

    @Override
    public long countByStatus(String status) {
        SHOP_STATUS_TYPES statusType = SHOP_STATUS_TYPES.valueOf(status.toUpperCase());
        return shopRepo.findByStatus(statusType).size();
    }

    @Override
    public long countAll() {
        return shopRepo.count();
    }

    private String generateSlug(String shopName) {
        String baseSlug = shopName.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");

        String slug = baseSlug;
        int counter = 1;
        while (shopRepo.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter;
            counter++;
        }
        return slug;
    }

    @Override
    @Transactional
    public ShopResponseDTO updateSlug(UUID shopId, String slug) {
        Shop shop = shopRepo.findById(shopId)
                .orElseThrow(() -> new EntryNotFoundException("Shop not found with ID: " + shopId));

        if (!slug.equals(shop.getSlug()) && shopRepo.existsBySlug(slug)) {
            throw new DuplicateEntryException("That portal link is already taken: " + slug);
        }

        shop.setSlug(slug);
        Shop saved = shopRepo.save(shop);
        log.info("Shop portal slug updated to '{}': {}", slug, shop.getName());
        return shopMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ShopResponseDTO updateShopProfile(UUID shopId, com.automobileproject.eap.dto.request.UpdateShopProfileRequestDTO dto) {
        Shop shop = shopRepo.findById(shopId)
                .orElseThrow(() -> new EntryNotFoundException("Shop not found with ID: " + shopId));

        if (dto.getName() != null && !dto.getName().isBlank()) {
            shop.setName(dto.getName().trim());
        }
        shop.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
        shop.setAddress(dto.getAddress() != null ? dto.getAddress().trim() : null);
        shop.setPhoneNumber(dto.getPhoneNumber() != null ? dto.getPhoneNumber().trim() : null);
        shop.setEmail(dto.getEmail() != null ? dto.getEmail().trim() : null);
        shop.setLogoUrl(dto.getLogoUrl() != null ? dto.getLogoUrl().trim() : null);
        shop.setBannerUrl(dto.getBannerUrl() != null ? dto.getBannerUrl().trim() : null);
        if (dto.getPrimaryColor() != null && !dto.getPrimaryColor().isBlank()) {
            shop.setPrimaryColor(dto.getPrimaryColor().trim());
        } else {
            shop.setPrimaryColor("#7c3aed");
        }

        Shop saved = shopRepo.save(shop);
        log.info("Shop profile updated successfully for shop ID {}", shopId);
        return shopMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ShopPortalResponseDTO getShopPortalData(String slug) {
        ShopResponseDTO shop = getShopBySlug(slug);

        if (!"ACTIVE".equals(shop.getStatus())) {
            throw new EntryNotFoundException("Shop not found");
        }

        ShopPageResponseDTO page = shopPageService.getPageByShopSlug(slug);

        List<ServiceResponseDTO> services = serviceRepo.findByShopId(shop.getId()).stream()
                .map(serviceMapper::toResponseDTO)
                .toList();

        List<ServiceCategoryResponseDTO> categories = serviceCategoryRepo.findByShopId(shop.getId()).stream()
                .map(serviceCategoryMapper::toResponseDTO)
                .toList();

        return ShopPortalResponseDTO.builder()
                .shop(shop)
                .page(page)
                .services(services)
                .categories(categories)
                .build();
    }

    @Override
    @Transactional
    public UserResponseDTO registerCustomerForShop(String slug, UserRequestDTO dto) {
        Shop shop = shopRepo.findBySlug(slug)
                .orElseThrow(() -> new EntryNotFoundException("Shop not found: " + slug));

        if (shop.getStatus() != SHOP_STATUS_TYPES.ACTIVE) {
            throw new ValidationException("This shop is not currently accepting registrations");
        }

        dto.setRole(ROLE_TYPES.CUSTOMER);
        return userService.registerCustomerForShop(shop.getId(), dto);
    }

    @Override
    @Transactional
    public LoginResponseDTO loginCustomerForShop(String slug, LoginRequestDTO dto) {
        Shop shop = shopRepo.findBySlug(slug)
                .orElseThrow(() -> new EntryNotFoundException("Shop not found: " + slug));

        if (shop.getStatus() != SHOP_STATUS_TYPES.ACTIVE) {
            throw new ValidationException("This shop is not currently active");
        }

        User user = userRepo.findByEmail(dto.getEmail())
                .orElseThrow(() -> new EntryNotFoundException("User not found"));

        if (user.getShop() == null || !user.getShop().getId().equals(shop.getId())) {
            throw new ValidationException("User is not registered with this shop");
        }

        return userService.login(dto);
    }

    @Override
    @Transactional(readOnly = true)
    public SuperAdminStatsResponseDTO getDashboardStats() {
        return SuperAdminStatsResponseDTO.builder()
                .totalShops(countAll())
                .pendingShops(countByStatus("PENDING_APPROVAL"))
                .activeShops(countByStatus("ACTIVE"))
                .suspendedShops(countByStatus("SUSPENDED"))
                .deactivatedShops(countByStatus("DEACTIVATED"))
                .build();
    }
}
