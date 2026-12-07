package ca.uottawa.car_hms.contracts.steps

import ca.uottawa.car_hms.application.dtos.queries.CreateHikeRequest
import ca.uottawa.car_hms.application.dtos.queries.RegisterHikerRequest
import ca.uottawa.car_hms.application.dtos.responses.HikeSummary
import ca.uottawa.car_hms.application.usecases.implementation.BrowseHikesImpl
import ca.uottawa.car_hms.application.usecases.implementation.CancelHikeImpl
import ca.uottawa.car_hms.application.usecases.implementation.CancelSignUpImpl
import ca.uottawa.car_hms.application.usecases.implementation.CloseHikeImpl
import ca.uottawa.car_hms.application.usecases.implementation.CreateHikeImpl
import ca.uottawa.car_hms.application.usecases.implementation.RegisterHikerImpl
import ca.uottawa.car_hms.application.usecases.implementation.SendHikeReminderImpl
import ca.uottawa.car_hms.application.usecases.implementation.SignUpForHikeImpl
import ca.uottawa.car_hms.application.usecases.implementation.UpdateHikerImpl
import ca.uottawa.car_hms.contracts.stubs.AuthorizationServiceStub
import ca.uottawa.car_hms.contracts.stubs.DomainEventEmitterStub
import ca.uottawa.car_hms.contracts.stubs.EmailServiceStub
import ca.uottawa.car_hms.contracts.stubs.HikeFactoryStub
import ca.uottawa.car_hms.contracts.stubs.HikeRepositoryStub
import ca.uottawa.car_hms.contracts.stubs.HikerFactoryStub
import ca.uottawa.car_hms.contracts.stubs.HikerRepositoryStub
import ca.uottawa.car_hms.contracts.stubs.InvitationCodeRepositoryStub
import ca.uottawa.car_hms.contracts.stubs.NotificationFactoryStub
import ca.uottawa.car_hms.contracts.stubs.NotificationRepositoryStub
import ca.uottawa.car_hms.contracts.stubs.RegistrationFactoryStub
import ca.uottawa.car_hms.contracts.stubs.RegistrationRepositoryStub
import ca.uottawa.car_hms.contracts.stubs.TestClock
import ca.uottawa.car_hms.contracts.stubs.TrailRepositoryStub
import ca.uottawa.car_hms.contracts.stubs.WeatherServiceStub
import ca.uottawa.car_hms.domain.common.DifficultyLevel
import ca.uottawa.car_hms.domain.hikers.core.EmailAddress
import ca.uottawa.car_hms.domain.hikers.core.EmergencyContact
import ca.uottawa.car_hms.domain.hikers.core.Hiker
import ca.uottawa.car_hms.domain.hikers.core.InvitationCode
import ca.uottawa.car_hms.domain.hikers.core.LiabilityWaiver
import ca.uottawa.car_hms.domain.hikers.core.MembershipStatus
import ca.uottawa.car_hms.domain.hikers.core.OrganizerCertification
import ca.uottawa.car_hms.domain.hikers.core.OrganizerLevel
import ca.uottawa.car_hms.domain.hikers.core.PersonName
import ca.uottawa.car_hms.domain.hikers.core.SkillLevel
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade
import ca.uottawa.car_hms.domain.hikers.facade.implementation.HikerFacadeImpl
import ca.uottawa.car_hms.domain.hikes.core.Capacity
import ca.uottawa.car_hms.domain.hikes.core.Hike
import ca.uottawa.car_hms.domain.hikes.core.HikeDetails
import ca.uottawa.car_hms.domain.hikes.core.HikeSchedule
import ca.uottawa.car_hms.domain.hikes.core.TrailSnapshot
import ca.uottawa.car_hms.domain.hikes.facade.HikeFacade
import ca.uottawa.car_hms.domain.hikes.facade.implementation.HikeFacadeImpl
import ca.uottawa.car_hms.domain.notifications.facade.NotificationFacade
import ca.uottawa.car_hms.domain.notifications.facade.implementation.NotificationFacadeImpl
import ca.uottawa.car_hms.domain.registrations.core.Registration
import ca.uottawa.car_hms.domain.registrations.facade.RegistrationFacade
import ca.uottawa.car_hms.domain.registrations.facade.implementation.RegistrationFacadeImpl
import ca.uottawa.car_hms.domain.trails.core.OpenSeason
import ca.uottawa.car_hms.domain.trails.core.Trail
import ca.uottawa.car_hms.domain.trails.facade.TrailFacade
import ca.uottawa.car_hms.domain.trails.facade.implementation.TrailFacadeImpl
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.MonthDay

/**
 * État partagé par toutes les définitions d'étapes d'un scénario.
 * Hooks.reset() le reconstruit avant chaque scénario avec un jeu de données de base :
 * un sentier, un organisateur certifié, un administrateur, des randonneurs et une randonnée ouverte.
 */
object TestWorld {
    const val TRAIL_ID = "T1"
    const val CLOSED_TRAIL_ID = "T-ferme"
    const val ORGANIZER_ID = "organisateur-1"
    const val ADMIN_ID = "admin-1"
    const val HIKER_ID = "randonneur-1"
    const val OTHER_HIKER_ID = "randonneur-2"
    const val THIRD_HIKER_ID = "randonneur-3"
    const val FOURTH_HIKER_ID = "randonneur-4"
    const val VALID_INVITATION = "INVITATION-VALIDE"
    const val INVALID_INVITATION = "INVITATION-INCONNUE"
    const val HIKE_CAPACITY = 2

    /** Moment de la mise en place, toujours avant la date limite d'inscription de la randonnée de base. */
    val SETUP_TIME: LocalDateTime = LocalDateTime.of(2026, 6, 1, 10, 0)

    lateinit var clock: TestClock
    lateinit var events: DomainEventEmitterStub
    lateinit var emails: EmailServiceStub
    lateinit var weather: WeatherServiceStub
    lateinit var authorization: AuthorizationServiceStub

    lateinit var hikerRepository: HikerRepositoryStub
    lateinit var invitationCodeRepository: InvitationCodeRepositoryStub
    lateinit var hikeRepository: HikeRepositoryStub
    lateinit var registrationRepository: RegistrationRepositoryStub
    lateinit var notificationRepository: NotificationRepositoryStub
    lateinit var trailRepository: TrailRepositoryStub

    lateinit var hikerFacade: HikerFacade
    lateinit var hikeFacade: HikeFacade
    lateinit var registrationFacade: RegistrationFacade
    lateinit var notificationFacade: NotificationFacade
    lateinit var trailFacade: TrailFacade

    lateinit var browseHikes: BrowseHikesImpl
    lateinit var registerHiker: RegisterHikerImpl
    lateinit var signUpForHike: SignUpForHikeImpl
    lateinit var cancelSignUp: CancelSignUpImpl
    lateinit var updateHiker: UpdateHikerImpl
    lateinit var closeHike: CloseHikeImpl
    lateinit var sendHikeReminder: SendHikeReminderImpl
    lateinit var createHike: CreateHikeImpl
    lateinit var cancelHike: CancelHikeImpl

    // État du scénario en cours
    lateinit var hikeId: String
    var hikerId: String = HIKER_ID
    var actorId: String = HIKER_ID
    var lastSuccess: Boolean? = null
    var lastId: String? = null
    var actionExecuted = false
    var hikeSnapshot: HikeDetails? = null
    var hikeCountBefore = 0
    var hikerCountBefore = 0
    var summaries: List<HikeSummary> = emptyList()
    lateinit var createHikeRequest: CreateHikeRequest
    lateinit var registerHikerRequest: RegisterHikerRequest

    val today: LocalDate get() = LocalDate.now(clock)
    val now: LocalDateTime get() = LocalDateTime.now(clock)

    fun reset() {
        clock = TestClock(SETUP_TIME)
        events = DomainEventEmitterStub()
        emails = EmailServiceStub()
        weather = WeatherServiceStub()
        authorization = AuthorizationServiceStub().apply { administratorIds.add(ADMIN_ID) }

        hikerRepository = HikerRepositoryStub()
        invitationCodeRepository = InvitationCodeRepositoryStub()
        hikeRepository = HikeRepositoryStub()
        registrationRepository = RegistrationRepositoryStub()
        notificationRepository = NotificationRepositoryStub()
        trailRepository = TrailRepositoryStub()

        hikerFacade = HikerFacadeImpl(HikerFactoryStub(), hikerRepository, invitationCodeRepository, events)
        hikeFacade = HikeFacadeImpl(HikeFactoryStub(), hikeRepository, events)
        registrationFacade = RegistrationFacadeImpl(RegistrationFactoryStub(), registrationRepository, events)
        notificationFacade = NotificationFacadeImpl(NotificationFactoryStub(), notificationRepository, emails, events)
        trailFacade = TrailFacadeImpl(trailRepository)

        browseHikes = BrowseHikesImpl(hikeFacade, hikerFacade)
        registerHiker = RegisterHikerImpl(hikerFacade, clock)
        signUpForHike = SignUpForHikeImpl(hikerFacade, hikeFacade, registrationFacade, notificationFacade, clock)
        cancelSignUp = CancelSignUpImpl(hikeFacade, registrationFacade, hikerFacade, notificationFacade, clock)
        updateHiker = UpdateHikerImpl(hikerFacade, authorization)
        closeHike = CloseHikeImpl(hikeFacade, clock)
        sendHikeReminder = SendHikeReminderImpl(
            hikeFacade, registrationFacade, hikerFacade, weather, notificationFacade, clock
        )
        createHike = CreateHikeImpl(hikerFacade, trailFacade, hikeFacade, clock)
        cancelHike = CancelHikeImpl(
            hikeFacade, authorization, registrationFacade, hikerFacade, notificationFacade, clock
        )

        hikerId = HIKER_ID
        actorId = HIKER_ID
        lastSuccess = null
        lastId = null
        actionExecuted = false
        hikeSnapshot = null
        summaries = emptyList()

        seedBaseData()
        hikeCountBefore = hikeRepository.count()
        hikerCountBefore = hikerRepository.count()
    }

    private fun seedBaseData() {
        val season = OpenSeason(MonthDay.of(5, 1), MonthDay.of(10, 31))
        trailRepository.add(
            Trail(TRAIL_ID, "Sentier des Loups", DifficultyLevel.MODERATE, true, season, "Stationnement P13", "Terre battue", true)
        )
        trailRepository.add(
            Trail(CLOSED_TRAIL_ID, "Sentier fermé", DifficultyLevel.EASY, false, season, "Stationnement P1", "Gravier", false)
        )
        invitationCodeRepository.save(InvitationCode(VALID_INVITATION))

        addHiker(ORGANIZER_ID, SkillLevel.ADVANCED).recordCertification(
            OrganizerCertification("CERT-0001", LocalDate.of(2026, 1, 1), LocalDate.of(2027, 12, 31), OrganizerLevel.LEVEL_3)
        )
        addHiker(HIKER_ID, SkillLevel.INTERMEDIATE)
        addHiker(OTHER_HIKER_ID, SkillLevel.INTERMEDIATE)
        addHiker(THIRD_HIKER_ID, SkillLevel.INTERMEDIATE)
        addHiker(FOURTH_HIKER_ID, SkillLevel.INTERMEDIATE)

        hikeId = addHike("randonnee-1", "Lever de soleil aux Loups", today.plusDays(10)).id

        val hikeDate = today.plusDays(10)
        createHikeRequest = CreateHikeRequest(
            organizerId = ORGANIZER_ID,
            title = "Boucle des Loups",
            description = "Randonnée d'une demi-journée.",
            trailId = TRAIL_ID,
            date = hikeDate,
            startTime = LocalTime.of(9, 0),
            durationMinutes = 180,
            registrationDeadline = hikeDate.minusDays(3).atTime(18, 0),
            capacity = 10
        )
        registerHikerRequest = RegisterHikerRequest(
            invitationCode = VALID_INVITATION,
            email = "nouveau.membre@example.com",
            password = "motDePasse!123",
            firstName = "Camille",
            lastName = "Gagnon",
            phone = "613-555-0101",
            address = "12 rue Rideau, Ottawa",
            dateOfBirth = LocalDate.of(1995, 3, 14),
            emergencyContactName = "Alex Gagnon",
            emergencyContactPhone = "613-555-0102",
            skillLevel = "INTERMEDIATE",
            liabilityWaiverAccepted = true,
            guardianAcceptance = false,
            guardianName = null
            
        )
    }

    fun emailOf(hikerId: String): String = "$hikerId@example.com"

    fun addHiker(
        id: String,
        skillLevel: SkillLevel,
        membershipStatus: MembershipStatus = MembershipStatus.ACTIVE
    ): Hiker = hikerRepository.save(
        Hiker(
            id = id,
            email = EmailAddress(emailOf(id)),
            password = "secret",
            name = PersonName("Prénom", id),
            phone = "613-555-0000",
            address = "1 rue Principale, Ottawa",
            dateOfBirth = LocalDate.of(1990, 1, 1),
            emergencyContact = EmergencyContact("Contact", "613-555-0001"),
            skillLevel = skillLevel,
            membershipStatus = membershipStatus,
            waiver = LiabilityWaiver(true, null)
        )
    )

    /** Ajoute une randonnée ouverte ; la date limite est cinq jours avant la randonnée. */
    fun addHike(
        id: String,
        title: String,
        date: LocalDate,
        trailName: String = "Sentier des Loups",
        difficulty: DifficultyLevel = DifficultyLevel.MODERATE,
        capacity: Int = HIKE_CAPACITY
    ): Hike = hikeRepository.save(
        Hike(
            id = id,
            title = title,
            description = "Description",
            trail = TrailSnapshot(TRAIL_ID, trailName, difficulty, "Stationnement P13"),
            organizerId = ORGANIZER_ID,
            schedule = HikeSchedule(date, LocalTime.of(9, 0), 180),
            registrationDeadline = date.minusDays(5).atTime(18, 0),
            capacity = Capacity(capacity),
            createdAt = SETUP_TIME
        )
    )

    fun hike(): Hike = hikeRepository.findById(hikeId)!!
    fun hikeDetails(): HikeDetails = hikeFacade.getHike(hikeId)!!
    fun hiker(id: String = hikerId): Hiker = hikerRepository.findById(id)!!
    fun registrations(): List<Registration> = registrationRepository.findByHikeId(hikeId)
    fun registrationOf(hikerId: String): Registration = registrations().last { it.hikerId == hikerId }

    /** Mise en place : inscription confirmée, faite avant la date limite. */
    fun confirm(hikerId: String) {
        check(hikeFacade.takePlace(hikeId, hikerId, SETUP_TIME)) { "Aucune place disponible pour la mise en place" }
        registrationFacade.signUp(hikeId, hikerId, placeAvailable = true, now = SETUP_TIME)
    }

    /** Mise en place : inscription en liste d'attente (la randonnée doit être complète). */
    fun waitlist(hikerId: String) {
        check(hike().capacity.isFull()) { "La randonnée doit être complète pour la mise en place" }
        registrationFacade.signUp(hikeId, hikerId, placeAvailable = false, now = SETUP_TIME)
    }

    /** Mise en place : remplit la randonnée avec des randonneurs de remplissage. */
    fun fillHike() {
        var index = 1
        while (!hike().capacity.isFull()) {
            val fillerId = "remplissage-${index++}"
            addHiker(fillerId, SkillLevel.INTERMEDIATE)
            confirm(fillerId)
        }
    }

    fun reachRegistrationDeadline() {
        clock.current = hike().registrationDeadline.plusHours(1)
    }

    fun snapshotHike() {
        hikeSnapshot = hikeDetails()
    }
}
