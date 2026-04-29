package mn.csm311.lab12.task2;

/**
 * Optional API-г зохистой ашигласан жишээ үйлчилгээ.
 */
public class GreetingService {

    private final UserRepository repository;

    public GreetingService(UserRepository repository) {
        this.repository = repository;
    }

    /**
     * Хэрэглэгч email-ээр олдсон бол "Сайн байна уу, {name}!" буцаана.
     * Олдоогүй бол "Сайн байна уу, Зочин!" буцаана.
     */
    public String greet(String email) {
        return repository.findByEmail(email)
                .map(user -> "Сайн байна уу, " + user.name() + "!")
                .orElse("Сайн байна уу, Зочин!");
    }
}
