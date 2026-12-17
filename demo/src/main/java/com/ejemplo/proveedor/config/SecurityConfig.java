package com.ejemplo.proveedor.config;

import jakarta.servlet.DispatcherType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.http.SessionCreationPolicy; // NUEVA IMPORTACIÓN
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; // NUEVA IMPORTACIÓN
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;
import com.ejemplo.proveedor.service.UserDetailsServiceImpl;
import com.ejemplo.proveedor.security.JwtAuthenticationFilter; // NUEVA IMPORTACIÓN

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtAuthenticationFilter jwtAuthFilter; // INYECTAMOS EL FILTRO

    public SecurityConfig(UserDetailsServiceImpl userDetailsService, JwtAuthenticationFilter jwtAuthFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    AuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationProvider authenticationProvider) {
        return new ProviderManager(authenticationProvider);
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(
                "https://zapateria-erp-front.web.app",
                "http://localhost:4200"));
        configuration.setAllowCredentials(true);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider) throws Exception {
        
        http.authenticationProvider(authenticationProvider)
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                // ¡VITAL! Le decimos a Spring que NO guarde sesiones (STATELESS)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Agregamos el filtro antes del filtro por defecto
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                
                .authorizeHttpRequests(authorize -> authorize
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/ws", "/ws/**", "/ws-native").permitAll()

                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                        .requestMatchers("/api/bitacora/**").hasRole("ADMIN")
                        .requestMatchers("/api/roles/**").hasRole("ADMIN")
                        .requestMatchers("/api/ventas/**").hasAnyRole("ADMIN", "VENTAS")
                        .requestMatchers("/api/cajas/**").hasAnyRole("ADMIN", "VENTAS")
                        .requestMatchers("/api/conteos-denominacion/**").hasAnyRole("ADMIN", "VENTAS")
                        .requestMatchers("/api/cortes-diarios/**").hasAnyRole("ADMIN", "VENTAS")
                        .requestMatchers("/api/cortes-mensuales/**").hasAnyRole("ADMIN", "VENTAS")
                        .requestMatchers("/api/turnos/**").hasAnyRole("ADMIN", "VENTAS")
                        .requestMatchers("/api/movimientos-caja/**").hasAnyRole("ADMIN", "VENTAS")
                        .requestMatchers("/api/cortes-semanales/**").hasAnyRole("ADMIN", "VENTAS")
                        .requestMatchers("/api/asientos-correccion/**").hasAnyRole("ADMIN", "VENTAS")
                        .requestMatchers("/api/clientes/**").hasAnyRole("ADMIN", "VENTAS")

                        .requestMatchers(HttpMethod.GET, "/api/productos/**")
                        .hasAnyRole("ADMIN", "INVENTARIOS", "VENTAS")
                        .requestMatchers("/api/inventarios/**", "/api/productos/**")
                        .hasAnyRole("ADMIN", "INVENTARIOS")
                        .requestMatchers("/api/producto-variantes/**", "/api/almacenes/**",
                            "/api/inventario-almacen/**", "/api/atributos-producto/**",
                            "/api/atributo-valores/**", "/api/producto-variante-atributos/**",
                            "/api/proveedor-almacen/**")
                        .hasAnyRole("ADMIN", "INVENTARIOS")
                        .requestMatchers("/api/universo/**").hasAnyRole("ADMIN", "INVENTARIOS")

                        .requestMatchers("/api/proveedores/**").hasAnyRole("ADMIN", "INVENTARIOS")
                        .requestMatchers("/api/cuentas-contables/**")
                        .hasAnyRole("ADMIN", "COMPRAS", "CONTABILIDAD", "INVENTARIOS")
                        .requestMatchers("/api/ordenes-compra/**")
                        .hasAnyRole("ADMIN", "COMPRAS", "INVENTARIOS")
                        .requestMatchers("/api/compras/**", "/api/detalle-compras/**")
                        .hasAnyRole("ADMIN", "COMPRAS", "INVENTARIOS")
                        .requestMatchers("/api/recepciones-mercancia/**")
                        .hasAnyRole("ADMIN", "RECEPCION", "INVENTARIOS")
                        .requestMatchers("/api/facturas-proveedor/**")
                        .hasAnyRole("ADMIN", "CONTABILIDAD")
                        .requestMatchers("/api/bancos/**")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_TESORERIA", "ROLE_CONTABILIDAD", "ROLE_VENTAS")
                        .requestMatchers("/api/politicas-aprobacion/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/bitacora-auditoria/**")
                        .hasAnyRole("ADMIN", "AUDITOR")
                        .requestMatchers("/api/bitacora-auditoria/**").hasRole("ADMIN")
                        .requestMatchers("/api/cuentas-por-cobrar/**", "/api/cuentas-por-cobrar-historia/**")
                        .hasAnyRole("ADMIN", "VENTAS", "CONTABILIDAD")
                        .requestMatchers("/api/cuentas-por-pagar/**")
                        .hasAnyRole("ADMIN", "CONTABILIDAD")
                        .requestMatchers("/api/reportes/**").hasAnyRole("ADMIN", "CONTABILIDAD")
                        .anyRequest().authenticated())
                .formLogin(form -> form.disable());

        return http.build();
    }
}
