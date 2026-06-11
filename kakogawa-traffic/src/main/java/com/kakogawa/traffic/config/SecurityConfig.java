package com.kakogawa.traffic.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // 画像や動画のアップロードをスムーズに行うため、一時的にCSRFを無効化
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/admin/**").authenticated() // /admin/から始まるURLは管理者専用（ログインが必要）
                .anyRequest().permitAll() // それ以外のトップページや一般投稿はログインなしで誰でもアクセス可能
            )
            .formLogin(form -> form
                .loginPage("/admin/login") // 管理者用の自作ログイン画面のURL
                .loginProcessingUrl("/admin/login")
                .defaultSuccessUrl("/admin/", true) // ログインに成功したときの移動先
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/admin/logout")
                .logoutSuccessUrl("/") // ログアウトしたら一般ユーザー用トップページに戻る
                .permitAll()
            );
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // テスト用の管理者アカウントを作成（ユーザー名: admin / パスワード: password）
        @SuppressWarnings("deprecation")
        UserDetails admin = User.withDefaultPasswordEncoder()
            .username("admin")
            .password("password")
            .roles("ADMIN")
            .build();
        return new InMemoryUserDetailsManager(admin);
    }
}
