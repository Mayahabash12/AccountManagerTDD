public class AccountManager {
    private final IPasswordEncoder passwordEncoder;
    private final ILogger logger;
    private final IUserRepository userRepository;


    public AccountManager(IPasswordEncoder passwordEncoder, ILogger logger, IUserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.logger = logger;
        this.userRepository = userRepository;
    }

    public RegistrationStatus registerUser(String username, String rawPassword) {


        if (username == null || username.trim().isEmpty() ||
                rawPassword == null || rawPassword.trim().isEmpty()) {

            return RegistrationStatus.INVALID_INPUT;
        }


        if (userRepository.userExists(username)) {
            return RegistrationStatus.INVALID_USERNAME_ALREADY_EXISTS;
        }

        if (rawPassword.length() < 8) {
            return RegistrationStatus.INVALID_FORMAT;
        }


        String hashedPassword = passwordEncoder.encode(rawPassword);
        userRepository.saveUser(username, hashedPassword);
        logger.logInfo("User registered successfully: " + username);

        return RegistrationStatus.SUCCESS;
    }
}
