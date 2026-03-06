<!DOCTYPE html>
<html>
<head>
    <title>Форма пользователя</title>
    <meta charset="UTF-8">
</head>
<body>
<h1><#if id??>Редактировать<#else>Создать</#if> пользователя</h1>

<form action="<#if id??>/users/${id}<#else>/users</#if>" method="post">
    <div>
        <label>Username:</label>
        <input type="text" name="username" value="${(user.username)!}" required>
    </div>
    <div>
        <label>Password:</label>
        <input type="password" name="password" <#if !id??>required</#if>>
    </div>
    <button type="submit">Сохранить</button>
    <a href="/users">Отмена</a>
</form>
</body>
</html>