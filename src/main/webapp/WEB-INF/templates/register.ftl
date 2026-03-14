<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Registration</title>
    </head>
    <body>

        <form action="/register" method="post">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

            <div>
                <label for="username">Username:</label>
                <input type="text" id="username" name="username" required/>
            </div>

            <div>
                <label for="password">Password:</label>
                <input type="password" id="password" name="password" required/>
            </div>

            <button type="submit">Register</button>
        </form>

    </body>
</html>