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
                <label for="name">Name:</label>
                <input type="text" name="name" required/>
            </div>

            <div>
                <label for="password">Password:</label>
                <input type="password" name="password" required/>
            </div>

            <button type="submit">Register</button>
        </form>

    </body>
</html>