<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Коментарі користувача: ${username}</title>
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

<div class="container">
    <a class="link" href="/books">&larr; Назад до списку книг</a>
    <h1>Коментарі користувача: ${username}</h1>

    <#if comments?size == 0>
        <p class="muted">Цей користувач ще не залишав коментарів.</p>
    <#else>
        <#list comments as c>
            <div class="card">
                <p style="margin:0 0 6px 0;"><strong>${c.createdAt}</strong></p>
                <p style="margin:0 0 8px 0;">${c.text}</p>
                <p style="margin:0;">Книга: <a class="link" href="/books/${c.book.id}">Book #${c.book.id} (${c.book.title})</a></p>
            </div>
        </#list>
    </#if>
</div>
</body>
</html>
