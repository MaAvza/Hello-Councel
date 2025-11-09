package com.lawoffice.legalconsultationplatform.config;

import com.lawoffice.legalconsultationplatform.services.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public AuthenticationManager authenticationManager() throws Exception {
        return super.authenticationManager();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userService).passwordEncoder(passwordEncoder);
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .authorizeRequests()
                // Public pages
                .antMatchers("/", "/home", "/register", "/login", "/error", "/404").permitAll()
                .antMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                .antMatchers("/h2-console/**").permitAll()
                .antMatchers("/content/feed").permitAll()
                .antMatchers("/appointments/available").permitAll()

                // Profile pages - authenticated users only
                .antMatchers("/profile").authenticated()
                .antMatchers("/profile/client").hasRole("CLIENT")
                .antMatchers("/profile/lawyer").hasRole("LAWYER")
                .antMatchers("/profile/admin").hasRole("LAWYER")

                // Client-specific pages
                .antMatchers("/content/ask-question").hasRole("CLIENT")
                .antMatchers("/appointments/book/**").hasRole("CLIENT")
                .antMatchers("/content/annotate-blog/**").hasRole("CLIENT")

                // Lawyer-specific pages
                .antMatchers("/content/create-blog").hasRole("LAWYER")
                .antMatchers("/content/answer-question/**").hasRole("LAWYER")
                .antMatchers("/appointments/manage").hasRole("LAWYER")
                .antMatchers("/appointments/create-slot").hasRole("LAWYER")
                .antMatchers("/appointments/delete-slot/**").hasRole("LAWYER")
                .antMatchers("/appointments/approve/**").hasRole("LAWYER")
                .antMatchers("/appointments/reject/**").hasRole("LAWYER")
                .antMatchers("/appointments/complete/**").hasRole("LAWYER")

                .antMatchers("/test/**").permitAll()

                .anyRequest().authenticated()
                .and()

                .formLogin()
                .loginPage("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler((request, response, authentication) -> {
                    response.sendRedirect("/profile");
                })
                .permitAll()
                .and()
                .logout()
                .logoutSuccessUrl("/")
                .permitAll()
                .and()
                .csrf().disable()
                .headers().frameOptions().sameOrigin().and()

                // Session management
                .sessionManagement()
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false);
    }
}