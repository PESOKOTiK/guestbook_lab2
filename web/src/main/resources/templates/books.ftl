<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Каталог книг — Spring Security</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="topbar">
    <a class="topbar-brand" href="/books">Book Catalog — Spring Security</a>
    <div class="topbar-user">
        <#if isAuthenticated>
            <span>Користувач: <strong>${principal.name}</strong></span>
            <span class="role-badge <#if isAdmin>role-admin<#else>role-user</#if>">${currentRole}</span>
            <a class="btn btn-sm btn-secondary" href="/comments">Мої коментарі</a>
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
    <div class="header">
        <div>
            <h1 style="margin:0;">Каталог книг</h1>
            <p class="muted" style="margin:4px 0 0 0;">
                Поточний користувач: <strong>${principal.name}</strong> (${currentRole})
                <#if !isAdmin> — режим перегляду (кнопки адміністратора приховані)</#if>
            </p>
        </div>
        <div class="actions-inline">
            <#if isAdmin>
                <a class="btn" href="/books/add">+ Додати книгу</a>
                <a class="btn btn-secondary" href="/h2-console" target="_blank">H2 Console</a>
            </#if>
        </div>
    </div>

    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>Назва книги</th>
            <th>Автор</th>
            <th>Рік</th>
            <th>Дії</th>
        </tr>
        </thead>
        <tbody>
        <#list books as b>
            <tr>
                <td>${b.id}</td>
                <td><a class="link" href="/books/${b.id}">${b.title}</a></td>
                <td>${b.author}</td>
                <td>${b.year?c}</td>
                <td>
                    <div class="actions-inline">
                        <a class="link" href="/books/${b.id}">Деталі та відгуки</a>
                        <#if isAdmin>
                            <a class="btn btn-sm btn-warning" href="/books/${b.id}/edit">Редагувати</a>
                            <form class="inline-form" action="/books/${b.id}/delete" method="post">
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <button type="submit" class="btn btn-sm btn-danger">Видалити</button>
                            </form>
                        </#if>
                    </div>
                </td>
            </tr>
        </#list>
        </tbody>
    </table>

    <div class="card">
        <strong>Коментарі користувачів:</strong>
        <#list users as u>
            <a class="link" style="margin-left: 14px;" href="/users/${u.id}/comments">@${u.username}</a>
        </#list>
    </div>
</div>
</body>
</html>
