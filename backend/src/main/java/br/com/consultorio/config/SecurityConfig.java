package br.com.consultorio.config;

import br.com.consultorio.auth.JwtAuthenticationFilter;
import br.com.consultorio.common.constants.ApiConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/** Segurança stateless baseada em JWT, com CORS por ambiente e erros no padrão RFC 7807. */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private static final String[] SWAGGER_PATHS = {
    "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**"
  };

  @Bean
  public SecurityFilterChain securityFilterChain(
      HttpSecurity http,
      JwtAuthenticationFilter jwtAuthenticationFilter,
      CorsConfigurationSource corsConfigurationSource,
      AppProperties appProperties,
      ObjectMapper objectMapper)
      throws Exception {
    boolean swaggerHabilitado =
        appProperties.openapi() != null && appProperties.openapi().enabled();

    http.csrf(AbstractHttpConfigurer::disable)
        .cors(cors -> cors.configurationSource(corsConfigurationSource))
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .httpBasic(AbstractHttpConfigurer::disable)
        .formLogin(AbstractHttpConfigurer::disable)
        .logout(AbstractHttpConfigurer::disable)
        .headers(Customizer.withDefaults())
        .exceptionHandling(
            handling ->
                handling
                    .authenticationEntryPoint(entryPoint(objectMapper))
                    .accessDeniedHandler(accessDeniedHandler(objectMapper)))
        .authorizeHttpRequests(
            auth -> {
              auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
              auth.requestMatchers(HttpMethod.POST, ApiConstants.AUTH_LOGIN_PATH).permitAll();
              auth.requestMatchers("/actuator/health", "/actuator/health/**").permitAll();
              if (swaggerHabilitado) {
                auth.requestMatchers(SWAGGER_PATHS).permitAll();
              }
              auth.anyRequest().authenticated();
            })
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }

  /**
   * Impede que o filtro JWT (um @Component) seja registrado também como filtro de servlet. Ele deve
   * rodar apenas dentro da cadeia do Spring Security; caso contrário o contexto de autenticação é
   * limpo antes de chegar aos controllers.
   */
  @Bean
  public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
      JwtAuthenticationFilter filter) {
    FilterRegistrationBean<JwtAuthenticationFilter> registration =
        new FilterRegistrationBean<>(filter);
    registration.setEnabled(false);
    return registration;
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource(AppProperties appProperties) {
    List<String> origens =
        appProperties.cors() != null && appProperties.cors().allowedOrigins() != null
            ? appProperties.cors().allowedOrigins()
            : List.of();

    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(origens);
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(
        List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE, HttpHeaders.ACCEPT));
    configuration.setExposedHeaders(List.of(HttpHeaders.LOCATION));
    configuration.setAllowCredentials(false);
    configuration.setMaxAge(3600L);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  private AuthenticationEntryPoint entryPoint(ObjectMapper objectMapper) {
    return (request, response, ex) -> {
      ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);
      problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "nao-autenticado"));
      problem.setTitle("Não autenticado");
      problem.setDetail("Autenticação necessária para acessar este recurso.");
      escrever(response, problem, objectMapper);
    };
  }

  private AccessDeniedHandler accessDeniedHandler(ObjectMapper objectMapper) {
    return (request, response, ex) -> {
      ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
      problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "acesso-negado"));
      problem.setTitle("Acesso negado");
      problem.setDetail("Você não tem permissão para acessar este recurso.");
      escrever(response, problem, objectMapper);
    };
  }

  private void escrever(
      HttpServletResponse response, ProblemDetail problem, ObjectMapper objectMapper)
      throws IOException {
    response.setStatus(problem.getStatus());
    response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");
    objectMapper.writeValue(response.getOutputStream(), problem);
  }
}
