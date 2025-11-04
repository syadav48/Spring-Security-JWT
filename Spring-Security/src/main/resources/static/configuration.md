Excellent and **very important** question 👏
You’ve understood *half of the magic* already — now let’s go deep and clear up the confusion completely.

---

## 🧠 What’s going on here (conceptually)

Spring Boot and Spring Security provide **default beans** — but when **you define your own beans** using `@Bean` methods, you are effectively **overriding or replacing** those default beans in the application context.

Spring follows a simple rule:

> If the same type of Bean already exists, and you define your own Bean of that type,
> then **your Bean takes precedence** (it overrides the default one).

---

Let’s go through your code step-by-step 👇

---

## ⚙️ 1️⃣ `@Configuration` + `@EnableWebSecurity`

```java
@Configuration
@EnableWebSecurity
public class WebSecurityConfig {
```

* `@Configuration` tells Spring this class **creates Beans**.
* `@EnableWebSecurity` activates **Spring Security’s default configuration** — it registers a default `SecurityFilterChain`, `AuthenticationManager`, etc.

But — you’re **customizing** that default setup by **declaring your own beans** below.

So yes: you’re **replacing (overriding)** the defaults where necessary.

---

## ⚙️ 2️⃣ `SecurityFilterChain`

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
    httpSecurity
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(
            request -> request.requestMatchers("register", "login").permitAll()
                    .anyRequest().authenticated()
        )
        .httpBasic(Customizer.withDefaults());
    return httpSecurity.build();
}
```

### 🧩 What’s happening

Spring Security, by default, creates its own filter chain.
But since you defined a `@Bean` of type `SecurityFilterChain`,
Spring now uses **your chain instead of the default one**.

✅ So yes, this **overrides** the default security filter configuration.

---

## ⚙️ 3️⃣ `UserDetailsService`

```java
//@Bean
public UserDetailsService userDetailsService(){
    UserDetails suryoday = ...
    return new InMemoryUserDetailsManager(suryoday, nitish);
}
```

When you **uncomment this**, Spring will register this Bean.
Otherwise, if you comment it out — Spring expects you to have **some other implementation**, e.g. from a **database-based** user repository.

### 🔍 What happens if you define it:

Spring Security internally also tries to configure a default `UserDetailsService` **if it doesn’t find one**.
But if you declare your own → **your version overrides the auto-configured one**.

---

## ⚙️ 4️⃣ `BCryptPasswordEncoder`

```java
@Bean
public BCryptPasswordEncoder bCryptPasswordEncoder(){
    return new BCryptPasswordEncoder(14);
}
```

Spring Boot **doesn’t automatically define a password encoder** unless you explicitly configure one.
So this one is your **custom bean** that you later inject into the authentication provider.

This bean becomes **shared** across the app, and any class that needs a `PasswordEncoder` can `@Autowired` it.

---

## ⚙️ 5️⃣ `AuthenticationProvider`

```java
@Bean
public AuthenticationProvider authenticationProvider(){
    DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
    daoAuthenticationProvider.setUserDetailsService(userDetailsService);
    daoAuthenticationProvider.setPasswordEncoder(bCryptPasswordEncoder());
    return daoAuthenticationProvider;
}
```

* You’re creating a **DAO-based authentication provider**.
* It uses your `UserDetailsService` + `PasswordEncoder`.
* Again — by doing this, you **override** the built-in authentication provider that Spring Security would otherwise create automatically.

In other words, you’re telling Spring:

> “Don’t use your default user lookup mechanism. Use my DAO-based provider instead.”

---

## ⚙️ 6️⃣ `AuthenticationManager`

```java
@Bean
public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
    return authenticationConfiguration.getAuthenticationManager();
}
```

This exposes the `AuthenticationManager` as a Bean.
Without this, it stays internal to Spring Security.
You only define this when you need to **manually perform authentication** (for example, inside a login endpoint).

Here, you’re **not overriding**, just **exposing** it so it’s injectable elsewhere.

---

## 🧩 So, summary of which ones **override** defaults:

| Bean                     | Purpose                          | Default Exists?             | You Overriding It?            |
| ------------------------ | -------------------------------- | --------------------------- | ----------------------------- |
| `SecurityFilterChain`    | Defines security rules & filters | ✅ Yes                       | ✅ Overridden                  |
| `UserDetailsService`     | Loads user info                  | ✅ (auto if needed)          | ✅ Overridden when uncommented |
| `BCryptPasswordEncoder`  | Encodes passwords                | ❌ No (must define yourself) | ❌ (Custom)                    |
| `AuthenticationProvider` | Handles authentication logic     | ✅ Yes                       | ✅ Overridden                  |
| `AuthenticationManager`  | Manages authentication           | ✅ Yes                       | ✅ Overridden/Exposed          |

---

## 🧠 Why this works — Spring Boot Auto-Configuration Logic

Spring Boot’s internal config always says:

> “Only create my default beans **if the user has not already defined one**.”

So, the flow is like:

```text
if (no SecurityFilterChain bean exists)
    register DefaultSecurityFilterChain
else
    use user-defined SecurityFilterChain
```

That’s how your custom beans **override** auto-configured ones automatically.
You’re not overwriting code — you’re replacing default beans in the application context.

---

## 🔁 Analogy — Think of it like a Plug-in System

Spring Security ships with **default plugs** (beans).
But you can **unplug** one and **plug in your own**, and Spring Boot respects that — it won’t try to insert duplicates.

---

## 🧬 Visualization of Bean Flow

```
Spring Boot starts
      ↓
Auto-config tries to register default beans
      ↓
Spring detects your @Configuration class
      ↓
You declare your own beans (SecurityFilterChain, AuthenticationProvider, etc.)
      ↓
Spring says “Oh, we already have these types — user-defined ones take priority.”
      ↓
Your security config completely takes effect
```

---

Would you like me to show you a short diagram or code comment flow showing how these beans **connect together internally** (i.e., `UserDetailsService → AuthenticationProvider → AuthenticationManager → SecurityFilterChain`)?
That’s usually the “aha!” moment where the whole Spring Security flow clicks.
