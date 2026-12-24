<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>403 Forbidden — Доступ заборонено</title>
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
    <p class="error-code">403</p>
    <h1>Доступ заборонено (Forbidden)</h1>
    <p class="muted" style="font-size:15px;">
        У вас недостатньо прав для виконання цієї дії або перегляду маршруту
        <#if deniedPath??><code>${deniedPath}</code></#if>.
    </p>
    <#if isAuthenticated>
        <div class="alert alert-error" style="text-align:left; margin-top:20px;">
            <strong>Поточний користувач:</strong> ${principal.name}<br/>
            <strong>Ваша роль:</strong> ${currentRole}<br/>
            <strong>Необхідна роль:</strong> ADMIN
        </div>
    </#if>
    <div style="margin-top:24px;">
        <a class="btn" href="/books">&larr; Повернутися до каталогу книг</a>
    </div>
</div>
</body>
</html>
