<!DOCTYPE html>
<html>
<head>
    <title>Пользователи</title>
    <meta charset="UTF-8">
</head>
<body>
<h1>Пользователи</h1>
<a href="/users/new">Добавить</a>
<table border="1">
    <tr>
        <th>ID</th>
        <th>Username</th>
        <th>Действия</th>
    </tr>
    <#list users as user>
        <tr>
            <td>${user.id}</td>
            <td>${user.username}</td>
            <td>
                <a href="/users/${user.id}/edit">Редактировать</a>
                <form action="/users/${user.id}/delete" method="post">
                    <button type="submit">Удалить</button>
                </form>
            </td>
        </tr>
    </#list>
</table>
<br>
<a href="/">На главную</a>
</body>
</html>