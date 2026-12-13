
package ca.uottawa.car_hms.infrastructure.config

import ca.uottawa.car_hms.application.services.*
import ca.uottawa.car_hms.application.usecases.*
import ca.uottawa.car_hms.application.usecases.implementation.*
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade
import ca.uottawa.car_hms.domain.hikers.facade.implementation.HikerFacadeImpl
import ca.uottawa.car_hms.domain.hikers.factories.HikerFactory
import ca.uottawa.car_hms.domain.hikers.repositories.HikerRepository
import ca.uottawa.car_hms.domain.hikers.repositories.InvitationCodeRepository
import ca.uottawa.car_hms.domain.hikes.facade.HikeFacade
import ca.uottawa.car_hms.domain.hikes.facade.implementation.HikeFacadeImpl
import ca.uottawa.car_hms.domain.hikes.factories.HikeFactory
import ca.uottawa.car_hms.domain.hikes.repositories.HikeRepository
import ca.uottawa.car_hms.domain.notifications.facade.NotificationFacade
import ca.uottawa.car_hms.domain.notifications.facade.implementation.NotificationFacadeImpl
import ca.uottawa.car_hms.domain.notifications.factories.NotificationFactory
import ca.uottawa.car_hms.domain.notifications.repositories.NotificationRepository
import ca.uottawa.car_hms.domain.registrations.facade.RegistrationFacade
import ca.uottawa.car_hms.domain.registrations.facade.implementation.RegistrationFacadeImpl
import ca.uottawa.car_hms.domain.registrations.factories.RegistrationFactory
import ca.uottawa.car_hms.domain.registrations.repositories.RegistrationRepository
import ca.uottawa.car_hms.domain.trails.facade.TrailFacade
import ca.uottawa.car_hms.domain.trails.facade.implementation.TrailFacadeImpl
import ca.uottawa.car_hms.domain.trails.repositories.TrailRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.time.ZoneId

@Configuration
class ApplicationConfiguration {

    // Shared system clock
    @Bean
    fun clock(): Clock = Clock.system(ZoneId.of("America/Toronto"))

    // -----------------------------------------------------
    // DOMAIN FACADES
    // -----------------------------------------------------

    @Bean
    fun hikerFacade(
        factory: HikerFactory,
        repository: HikerRepository,
        invitationRepository: InvitationCodeRepository,
        eventEmitter: DomainEventEmitter
    ): HikerFacade =
        HikerFacadeImpl(
            factory,
            repository,
            invitationRepository,
            eventEmitter
        )

    @Bean
    fun hikeFacade(
        factory: HikeFactory,
        repository: HikeRepository,
        eventEmitter: DomainEventEmitter
    ): HikeFacade =
        HikeFacadeImpl(factory, repository, eventEmitter)

    @Bean
    fun registrationFacade(
        factory: RegistrationFactory,
        repository: RegistrationRepository,
        eventEmitter: DomainEventEmitter
    ): RegistrationFacade =
        RegistrationFacadeImpl(factory, repository, eventEmitter)

    @Bean
    fun notificationFacade(
        factory: NotificationFactory,
        repository: NotificationRepository,
        emailService: EmailService,
        eventEmitter: DomainEventEmitter
    ): NotificationFacade =
        NotificationFacadeImpl(
            factory,
            repository,
            emailService,
            eventEmitter
        )

    @Bean
    fun trailFacade(
        repository: TrailRepository
    ): TrailFacade =
        TrailFacadeImpl(repository)

    // -----------------------------------------------------
    // APPLICATION USE CASES
    // -----------------------------------------------------

    @Bean
    fun authenticateHiker(
        credentialService: HikerCredentialService,
        hikerFacade: HikerFacade,
        authorizationService: AuthorizationService
    ): AuthenticateHiker =
        AuthenticateHikerImpl(
            credentialService,
            hikerFacade,
            authorizationService
        )

    @Bean
    fun browseHikes(
        hikeFacade: HikeFacade,
        hikerFacade: HikerFacade
    ): BrowseHikes =
        BrowseHikesImpl(hikeFacade, hikerFacade)

    @Bean
    fun registerHiker(
        hikerFacade: HikerFacade,
        clock: Clock
    ): RegisterHiker =
        RegisterHikerImpl(hikerFacade, clock)

    @Bean
    fun createHike(
        hikerFacade: HikerFacade,
        trailFacade: TrailFacade,
        hikeFacade: HikeFacade,
        clock: Clock
    ): CreateHike =
        CreateHikeImpl(
            hikerFacade,
            trailFacade,
            hikeFacade,
            clock
        )

    @Bean
    fun signUpForHike(
        hikerFacade: HikerFacade,
        hikeFacade: HikeFacade,
        registrationFacade: RegistrationFacade,
        notificationFacade: NotificationFacade,
        clock: Clock
    ): SignUpForHike =
        SignUpForHikeImpl(
            hikerFacade,
            hikeFacade,
            registrationFacade,
            notificationFacade,
            clock
        )

    @Bean
    fun cancelSignUp(
        hikeFacade: HikeFacade,
        registrationFacade: RegistrationFacade,
        hikerFacade: HikerFacade,
        notificationFacade: NotificationFacade,
        clock: Clock
    ): CancelSignUp =
        CancelSignUpImpl(
            hikeFacade,
            registrationFacade,
            hikerFacade,
            notificationFacade,
            clock
        )

    @Bean
    fun cancelHike(
        hikeFacade: HikeFacade,
        authorizationService: AuthorizationService,
        registrationFacade: RegistrationFacade,
        hikerFacade: HikerFacade,
        notificationFacade: NotificationFacade,
        clock: Clock
    ): CancelHike =
        CancelHikeImpl(
            hikeFacade,
            authorizationService,
            registrationFacade,
            hikerFacade,
            notificationFacade,
            clock
        )

    @Bean
    fun closeHike(
        hikeFacade: HikeFacade,
        clock: Clock
    ): CloseHike =
        CloseHikeImpl(hikeFacade, clock)

    @Bean
    fun updateHiker(
        hikerFacade: HikerFacade,
        authorizationService: AuthorizationService
    ): UpdateHiker =
        UpdateHikerImpl(hikerFacade, authorizationService)

    @Bean
    fun generateTrailUsageReport(
        authorizationService: AuthorizationService,
        trailFacade: TrailFacade,
        reportService: TrailUsageReportService
    ): GenerateTrailUsageReport =
        GenerateTrailUsageReportImpl(
            authorizationService,
            trailFacade,
            reportService
        )

    @Bean
    fun getHikerNotifications(
        hikerFacade: HikerFacade,
        notificationFacade: NotificationFacade
    ): GetHikerNotifications =
        GetHikerNotificationsImpl(hikerFacade, notificationFacade)

    @Bean
    fun sendHikeReminder(
        hikeFacade: HikeFacade,
        registrationFacade: RegistrationFacade,
        hikerFacade: HikerFacade,
        weatherService: WeatherService,
        notificationFacade: NotificationFacade,
        clock: Clock
    ): SendHikeReminder =
        SendHikeReminderImpl(
            hikeFacade,
            registrationFacade,
            hikerFacade,
            weatherService,
            notificationFacade,
            clock
        )
}
