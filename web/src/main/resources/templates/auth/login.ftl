<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Вхід — Каталог книг (Spring Security)</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="topbar">
    <a class="topbar-brand" href="/login">Book Catalog — Spring Security</a>
    <div class="topbar-user">
        <a class="btn btn-sm" href="/register">Реєстрація</a>
    </div>
</div>

<div class="auth-container">
    <h1 style="margin-top:0;">Вхід у систему</h1>
    <p class="muted">Авторизуйтесь для перегляду каталогу книг та коментарів.</p>

    <#if errorMessage??>
        <div class="alert alert-error">${errorMessage}</div>
    </#if>
    <#if successMessage??>
        <div class="alert alert-success">${successMessage}</div>
    </#if>

    <form action="/login" method="post">
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <label for="username">Логін:</label>
        <input id="username" type="text" name="username" placeholder="Введіть логін" required autofocus />

        <label for="password">Пароль:</label>
        <input id="password" type="password" name="password" placeholder="Введіть пароль" required />

        <div style="margin-top: 18px;">
            <button type="submit" class="btn" style="width:100%;">Увійти</button>
        </div>
    </form>

    <p style="margin-top:16px; text-align:center; font-size:14px;">
        Ще не маєте акаунту? <a class="link" href="/register">Зареєструватися</a>
    </p>

    <div class="card" style="margin-top:20px; font-size:13px;">
        <strong>Тестові облікові записи (BCrypt у БД):</strong>
        <ul style="margin:8px 0 0 18px; padding:0;">
            <li><code>pesokotik</code> / <code>admin123</code> — <span class="role-badge role-admin">ADMIN</span></li>
            <li><code>evgenia</code> / <code>user123</code> — <span class="role-badge role-user">USER</span></li>
            <li><code>student_sumdu</code> / <code>user123</code> — <span class="role-badge role-user">USER</span></li>
        </ul>
    </div>
</div>
</body>
</html>
