<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>${book.title} — Деталі та коментарі</title>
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
    <a class="link" href="/books">&larr; Назад до каталогу</a>

    <div class="card">
        <div class="header" style="margin-bottom:8px;">
            <h1 style="margin:0;">${book.title}</h1>
            <#if isAdmin>
                <div class="actions-inline">
                    <a class="btn btn-sm btn-warning" href="/books/${book.id}/edit">Редагувати</a>
                    <form class="inline-form" action="/books/${book.id}/delete" method="post">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>
                        <button type="submit" class="btn btn-sm btn-danger">Видалити книгу</button>
                    </form>
                </div>
            </#if>
        </div>
        <p><strong>Автор:</strong> ${book.author} | <strong>Рік видання:</strong> ${book.year?c}</p>
        <p>${book.description}</p>
    </div>

    <h2>Коментарі до книги (${comments?size})</h2>
    <#if comments?size == 0>
        <p class="muted">Поки що немає жодного коментаря. Будьте першим!</p>
    <#else>
        <#list comments as c>
            <div style="padding:12px 0; border-bottom:1px solid #e2e8f0; display:flex; justify-content:space-between; align-items:flex-start;">
                <div>
                    <p style="margin:0 0 6px 0;">
                        Автор: <a class="link" href="/users/${c.user.id}/comments">@${c.user.username}</a>
                        <span class="muted">(${c.createdAt})</span>
                    </p>
                    <p style="margin:0;">${c.text}</p>
                </div>
                <#if isAdmin>
                    <form class="inline-form" action="/comments/${c.id}/delete" method="post">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>
                        <input type="hidden" name="bookId" value="${book.id}"/>
                        <button type="submit" class="btn btn-sm btn-danger">Видалити</button>
                    </form>
                </#if>
            </div>
        </#list>
    </#if>

    <form class="card" action="/books/${book.id}/comments" method="post">
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>
        <h3 style="margin-top:0;">Додати новий коментар від імені <strong>${principal.name}</strong></h3>
        <label>Текст коментаря:</label>
        <textarea name="text" rows="3" placeholder="Напишіть ваш відгук про книгу..." required></textarea>
        <div style="margin-top:12px;">
            <button type="submit" class="btn">Опублікувати коментар</button>
        </div>
    </form>
</div>
</body>
</html>
