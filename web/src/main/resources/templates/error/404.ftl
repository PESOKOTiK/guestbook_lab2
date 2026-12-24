<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>404 Not Found — Сторінку не знайдено</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="topbar">
    <a class="topbar-brand" href="/books">Book Catalog — Spring Security</a>
    <div class="topbar-user">
        <#if isAuthenticated>
            <span>Користувач: <strong>${principal.name}</strong></span>
            <span class="role-badge <#if isAdmin>role-admin<#else>role-user</#if>">${currentRole}</span>
            <form class="inline-form" action="/logout" method="post">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>
                <button type="submit" class="btn btn-logout">Вийти</button>
            </form>
        </#if>
    </div>
</div>

<div class="container" style="max-width:640px; text-align:center; padding:42px 30px;">
    <p class="error-code" style="color:#2563eb;">404</p>
    <h1>Сторінку не знайдено (Not Found)</h1>
    <p class="muted" style="font-size:15px;">
        ${errorMessage!'Запитану сторінку не знайдено.'}
        <#if requestedPath??><br/>Шлях: <code>${requestedPath}</code></#if>
    </p>
    <div style="margin-top:24px;">
        <a class="btn" href="/books">&larr; Повернутися до каталогу книг</a>
    </div>
</div>
</body>
</html>
