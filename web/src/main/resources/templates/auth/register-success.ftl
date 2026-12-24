<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Підтвердження акаунту — Spring Security</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="topbar">
    <a class="topbar-brand" href="/login">Book Catalog — Spring Security</a>
    <div class="topbar-user">
        <a class="btn btn-sm btn-secondary" href="/login">Вхід</a>
    </div>
</div>

<div class="auth-container" style="max-width:560px;">
    <h1 style="margin-top:0;">Акаунт створено!</h1>
    <div class="alert alert-success">
        Користувача <strong>${registeredUser.username}</strong> успішно зареєстровано з роллю <code>${registeredUser.role}</code>.
    </div>

    <div class="card">
        <p style="margin-top:0;"><strong>Крок підтвердження Email (${registeredUser.email}):</strong></p>
        <p class="muted">
            Для активації акаунту перед входом перейдіть за посиланням підтвердження (воно також зафіксоване у серверних логах):
        </p>
        <p style="word-break:break-all; background:#fff; padding:10px; border:1px solid #cbd5e1; border-radius:6px;">
            <code>${confirmUrl}</code>
        </p>
        <a class="btn" href="${confirmUrl}">Підтвердити акаунт зараз &rarr;</a>
    </div>

    <p style="margin-top:16px;">
        <a class="link" href="/login">Перейти на сторінку входу</a>
    </p>
</div>
</body>
</html>
