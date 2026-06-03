package com.street.pong;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.street.pong.config.SecurityConfig;
import com.street.pong.config.security.AccessTokenService;
import com.street.pong.config.security.ContextTokenService;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.mock.web.MockPart;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTransactionalTestNGSpringContextTests;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.StatusResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.filter.CharacterEncodingFilter;
import org.testng.annotations.BeforeMethod;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ContextConfiguration(classes = {PongApplication.class})
@SpringBootTest(
        classes = {SecurityConfig.class},
        webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
public abstract class AbstractIntegrationIT extends AbstractTransactionalTestNGSpringContextTests {

    private static final String DEFAULT_EMAIL = "andrefranco001@gmail.com";

    public static final MultiValueMap<String, String> BASIC_AUTH_TOKENS = new LinkedMultiValueMap<>();

    @Autowired
    private WebApplicationContext webApplicationContext;
    private MockMvc mvc;

    @Autowired
    protected ObjectMapper objectMapper;
    @Autowired
    private AccessTokenService accessTokenService;
    @Autowired
    private ContextTokenService contextTokenService;
    @Autowired
    private UsuarioRepository usuarioRepository;

    @SneakyThrows
    @BeforeMethod
    protected void beforeMethod() {
        this.mvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .addFilters(new CharacterEncodingFilter("UTF-8", true))
                .build();
        setTokens(DEFAULT_EMAIL);
    }

    protected void setTokens(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email);

        String accessToken = accessTokenService.generateAccessToken(
                usuario.getUuid(), email, usuario.getTipoUsuario());
        String contextToken = contextTokenService.generateContextToken(email, usuario.getTipoUsuario());

        BASIC_AUTH_TOKENS.clear();
        BASIC_AUTH_TOKENS.add("Authorization", "Bearer " + accessToken);
        BASIC_AUTH_TOKENS.add("contextToken", contextToken);
    }

    public StatusResultMatchers getStatus() {
        return status();
    }

    @SneakyThrows
    public ResultActions getRequest(String url,
                                    ResultMatcher expectedStatus,
                                    MultiValueMap<String, String> optionalHeaders) {
        var requestBuilder = MockMvcRequestBuilders.get(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON);

        if (optionalHeaders != null && !optionalHeaders.isEmpty()) {
            optionalHeaders.forEach(requestBuilder::header);
        }

        return mvc.perform(requestBuilder)
                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        result.getResolvedException().printStackTrace();
                    }
                })
                .andExpect(expectedStatus);
    }

    @SneakyThrows
    public ResultActions getRequest(String url,
                                    MultiValueMap<String, String> params,
                                    ResultMatcher expectedStatus,
                                    MultiValueMap<String, String> optionalHeaders) {
        var requestBuilder = MockMvcRequestBuilders.get(url)
                .params(params)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON);

        if (optionalHeaders != null && !optionalHeaders.isEmpty()) {
            optionalHeaders.forEach(requestBuilder::header);
        }

        return mvc.perform(requestBuilder)
                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        result.getResolvedException().printStackTrace();
                    }
                })
                .andExpect(expectedStatus);
    }

    @SneakyThrows
    public ResultActions multipartRequest(String url,
                                          Object dados,
                                          MockMultipartFile foto,
                                          ResultMatcher expectedStatus,
                                          MultiValueMap<String, String> optionalHeaders) {
        MockPart dadosPart = new MockPart("dados", objectMapper.writeValueAsBytes(dados));
        dadosPart.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        var requestBuilder = MockMvcRequestBuilders.multipart(url).part(dadosPart);

        if (foto != null) {
            requestBuilder.file(foto);
        }

        if (optionalHeaders != null && !optionalHeaders.isEmpty()) {
            optionalHeaders.forEach(requestBuilder::header);
        }

        return mvc.perform(requestBuilder)
                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        result.getResolvedException().printStackTrace();
                    }
                })
                .andExpect(expectedStatus);
    }

    @SneakyThrows
    public ResultActions postRequest(String url,
                                     String content,
                                     ResultMatcher expectedStatus,
                                     MultiValueMap<String, String> optionalHeaders) {
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post(url)
                .characterEncoding("UTF-8")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON);

        if (content != null) {
            requestBuilder.content(content);
        }

        if (optionalHeaders != null && !optionalHeaders.isEmpty()) {
            optionalHeaders.forEach(requestBuilder::header);
        }

        return mvc.perform(requestBuilder)
                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        result.getResolvedException().printStackTrace();
                    }
                })
                .andExpect(expectedStatus);
    }
}
