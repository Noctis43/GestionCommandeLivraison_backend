package com.TPE.GestionCommandeLivraison.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        RequestMatcher apiRequests = request -> request.getRequestURI().startsWith("/api/");

        http
          .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
          .authorizeHttpRequests(auth -> auth
              .requestMatchers("/login", "/register", "/error-403", "/assets/**").permitAll() // /assets/** : CSS, JS, polices et icônes du frontend
              .requestMatchers("/admin/**").hasRole("ADMIN")
              .requestMatchers("/client/**").hasRole("CLIENT")
              .requestMatchers("/commercial/**").hasRole("COMMERCIAL")
              .requestMatchers("/production/**").hasRole("RESPONSABLE_PRODUCTION")
              .requestMatchers("/operateur/**").hasRole("OPERATEUR")
              .requestMatchers("/qualite/**").hasRole("CONTROLEUR_QUALITE")
              .requestMatchers("/livraison/**").hasRole("RESPONSABLE_LIVRAISON")
              .requestMatchers("/livreur/**").hasRole("LIVREUR")
              .requestMatchers("/api/users/**").hasRole("ADMIN")
              .requestMatchers(HttpMethod.POST, "/api/orders/**").hasRole("CLIENT")
              .requestMatchers(HttpMethod.POST, "/api/production-orders").hasRole("COMMERCIAL")
              .requestMatchers("/api/clients/**").hasAnyRole("CLIENT", "COMMERCIAL", "ADMIN")
              .requestMatchers("/api/delivery-orders/**").hasAnyRole("CLIENT", "ADMIN", "RESPONSABLE_LIVRAISON", "LIVREUR")
              .requestMatchers("/api/production-orders/**").hasAnyRole("CLIENT", "COMMERCIAL", "ADMIN", "RESPONSABLE_PRODUCTION", "OPERATEUR", "CONTROLEUR_QUALITE", "RESPONSABLE_LIVRAISON")
              .requestMatchers("/api/deliverers/**").hasAnyRole("RESPONSABLE_LIVRAISON", "ADMIN", "LIVREUR")
              .requestMatchers("/api/vehicles/**").hasAnyRole("RESPONSABLE_LIVRAISON", "ADMIN")
              .requestMatchers("/api/zones/**").hasAnyRole("RESPONSABLE_LIVRAISON", "ADMIN")
              .requestMatchers("/api/incidents/**").hasAnyRole("RESPONSABLE_LIVRAISON", "ADMIN", "LIVREUR")
              .requestMatchers("/api/assignments/**").hasAnyRole("RESPONSABLE_LIVRAISON", "ADMIN", "LIVREUR")
              .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
              .requestMatchers(HttpMethod.GET, "/api/reference-data").permitAll()
              .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
              .requestMatchers(HttpMethod.POST, "/api/products/**").hasRole("ADMIN")
              .requestMatchers(HttpMethod.PUT, "/api/products/**").hasRole("ADMIN")
              .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
              .requestMatchers("/api/pricing-grids/**").hasRole("ADMIN")
              .requestMatchers(HttpMethod.GET, "/api/statistics/production").hasAnyRole("ADMIN", "RESPONSABLE_PRODUCTION")
              .requestMatchers("/api/statistics/**").hasRole("ADMIN")
              .requestMatchers("/api/history/**").hasRole("ADMIN")
              .anyRequest().authenticated()
          )
          .formLogin(form -> form
              .loginPage("/login")
              .successHandler(roleBasedAuthenticationSuccessHandler())
              .permitAll()
          )
          .logout(logout -> logout
              .logoutRequestMatcher(request -> "/logout".equals(request.getRequestURI()))
              .logoutSuccessUrl("/login?logout")
              .invalidateHttpSession(true)
              .clearAuthentication(true)
              .permitAll()
          )
          .httpBasic(Customizer.withDefaults())
          .exceptionHandling(ex -> ex
              .defaultAuthenticationEntryPointFor(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), apiRequests)
              .defaultAccessDeniedHandlerFor((request, response, accessDeniedException) -> response.setStatus(HttpServletResponse.SC_FORBIDDEN), apiRequests)
              .accessDeniedPage("/error-403")
          );

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler roleBasedAuthenticationSuccessHandler() {
        return (request, response, authentication) -> {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            boolean isCommercial = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_COMMERCIAL"));
            boolean isClient = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENT"));
            boolean isResponsableProduction = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_RESPONSABLE_PRODUCTION"));
            boolean isOperateur = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_OPERATEUR"));
            boolean isControleurQualite = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_CONTROLEUR_QUALITE"));
            boolean isResponsableLivraison = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_RESPONSABLE_LIVRAISON"));
            boolean isLivreur = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_LIVREUR"));

            String targetUrl = "/";
            if (isAdmin) {
                targetUrl = "/admin/dashboard";
            } else if (isCommercial) {
                targetUrl = "/commercial/clients";
            } else if (isClient) {
                targetUrl = "/client/catalog";
            } else if (isResponsableProduction) {
                targetUrl = "/production/dashboard";
            } else if (isOperateur) {
                targetUrl = "/operateur/steps";
            } else if (isControleurQualite) {
                targetUrl = "/qualite/queue";
            } else if (isResponsableLivraison) {
                targetUrl = "/livraison/dashboard";
            } else if (isLivreur) {
                targetUrl = "/livreur/deliveries/current";
            }

            new DefaultRedirectStrategy().sendRedirect(request, response, targetUrl);
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
