<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Реєстрація — Каталог книг (Spring Security)</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="topbar">
    <a class="topbar-brand" href="/login">Book Catalog — Spring Security</a>
    <div class="topbar-user">
        <a class="btn btn-sm btn-secondary" href="/login">Вхід</a>
    </div>
</div>

<div class="auth-container">
    <h1 style="margin-top:0;">Реєстрація користувача</h1>
    <p class="muted">Новий акаунт автоматично отримує роль <strong>USER</strong>, а пароль хешується через <code>BCrypt</code>.</p>

    <#if errorMessage??>
        <div class="alert alert-error">${errorMessage}</div>
    </#if>

    <form action="/register" method="post">
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <label for="username">Логін:</label>
        <input id="username" type="text" name="username" value="${username!''}" placeholder="Наприклад: new_reader" required autofocus />

        <label for="email">Email (для підтвердження):</label>
        <input id="email" type="email" name="email" value="${email!''}" placeholder="reader@sumdu.edu.ua" required />

        <label for="password">Пароль (мін. 4 символи):</label>
        <input id="password" type="password" name="password" placeholder="Введіть пароль" required />

        <label for="confirmPassword">Підтвердження паролю:</label>
        <input id="confirmPassword" type="password" name="confirmPassword" placeholder="Повторіть пароль" required />

        <div style="margin-top: 18px;">
            <button type="submit" class="btn" style="width:100%;">Зареєструватися</button>
        </div>
    </form>

    <p style="margin-top:16px; text-align:center; font-size:14px;">
        Вже зареєстровані? <a class="link" href="/login">Повернутися до входу</a>
    </p>
</div>
</body>
</html>
