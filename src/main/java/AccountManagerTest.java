import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class AccountManagerTest {


    @Mock
    private IPasswordEncoder passwordEncoder;
    @Mock
    private ILogger logger;
    @Mock
    private IUserRepository userRepository;

    @InjectMocks
    private AccountManager accountManager;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);
    }


    @Test
    void shouldReturnSuccess_And_CallDependencies_WhenCredentialsAreValid() {

        String username = "testUser";
        String password = "StrongPassword1";
        String hashedPassword = "mockedHash";


        when(userRepository.userExists(username)).thenReturn(false);

        when(passwordEncoder.encode(password)).thenReturn(hashedPassword);


        RegistrationStatus result = accountManager.registerUser(username, password);

        assertEquals(RegistrationStatus.SUCCESS, result, "Should return SUCCESS for valid credentials.");

        verify(passwordEncoder, times(1)).encode(password);
        verify(userRepository, times(1)).saveUser(username, hashedPassword);
        verify(logger, times(1)).logInfo(anyString());
    }
    @Test
    void shouldReturnInvalidInput_WhenUsernameIsEmpty() {

        RegistrationStatus result = accountManager.registerUser("", "ValidPassword123");

        assertEquals(RegistrationStatus.INVALID_INPUT, result);

        verify(userRepository, times(0)).saveUser(anyString(), anyString());
        verify(logger, times(0)).logInfo(anyString());
    }
    @Test
    void shouldReturnInvalidFormat_WhenPasswordIsLessThanEightChars() {

        String shortPassword = "short";

        RegistrationStatus result = accountManager.registerUser("testUser", shortPassword);

        assertEquals(RegistrationStatus.INVALID_FORMAT, result);

        verify(userRepository, times(0)).saveUser(anyString(), anyString());
        verify(passwordEncoder, times(0)).encode(anyString());
    }
    @Test
    void shouldReturnUserAlreadyExists_WhenUsernameIsFoundInRepository() {

        String existingUsername = "existingUser";
        String validPassword = "LongPassword123";

        when(userRepository.userExists(existingUsername)).thenReturn(true);

        RegistrationStatus result = accountManager.registerUser(existingUsername, validPassword);

        assertEquals(RegistrationStatus.INVALID_USERNAME_ALREADY_EXISTS, result);

        verify(userRepository, times(0)).saveUser(anyString(), anyString());
        verify(passwordEncoder, times(0)).encode(anyString());
        verify(logger, times(0)).logInfo(anyString());
    }
}