<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Регистрация</title>
    </head>
    <body>
        <h2>Регистрация</h2>

        <#if error??>
            ${error}
        </#if>

        <#if message??>
            ${message}
        </#if>

        <form action="/register" method="post">

            <div>
                <label>Имя пользователя:</label>
                <input type="text" name="name" required/>
            </div>

            <div>
                <label>Email:</label>
                <input type="email" name="email" required/>
            </div>

            <div>
                <label>Пароль:</label>
                <input type="password" name="password" required/>
            </div>

            <button type="submit">Зарегистрироваться</button>
        </form>

        <p>Уже есть аккаунт? <a href="/login">Войти</a></p>
    </body>
</html>