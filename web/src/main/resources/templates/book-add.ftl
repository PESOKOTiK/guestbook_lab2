<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Додати книгу — Admin</title>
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

<div class="container" style="max-width:560px;">
    <h1 style="margin-top:0;">Додати нову книгу</h1>
    <form action="/books/add" method="post">
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <label>Назва книги:</label>
        <input type="text" name="title" required />

        <label>Автор:</label>
        <input type="text" name="author" required />

        <label>Рік видання:</label>
        <input type="number" name="year" value="2024" required />

        <label>Опис:</label>
        <textarea name="description" rows="3"></textarea>

        <div style="margin-top:18px;" class="actions-inline">
            <button type="submit" class="btn">Зберегти</button>
            <a class="btn btn-secondary" href="/books">Скасувати</a>
        </div>
    </form>
</div>
</body>
</html>
