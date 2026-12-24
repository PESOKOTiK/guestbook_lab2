<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Редагувати книгу — Admin</title>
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
    <h1 style="margin-top:0;">Редагувати книгу #${book.id}</h1>
    <form action="/books/${book.id}/edit" method="post">
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <label>Назва книги:</label>
        <input type="text" name="title" value="${book.title}" required />

        <label>Автор:</label>
        <input type="text" name="author" value="${book.author}" required />

        <label>Рік видання:</label>
        <input type="number" name="year" value="${book.year?c}" required />

        <label>Опис:</label>
        <textarea name="description" rows="3">${book.description!''}</textarea>

        <div style="margin-top:18px;" class="actions-inline">
            <button type="submit" class="btn">Оновити</button>
            <a class="btn btn-secondary" href="/books">Скасувати</a>
        </div>
    </form>
</div>
</body>
</html>
