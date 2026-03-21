<!DOCTYPE html>
<html>
<head>
    <title>Public Notes</title>
</head>
<body>
<h1>Public Notes</h1>

<#list notes as note>
    <div>
        <h3>${note.title}</h3>
        <p>${note.content}</p>
        <p>Author: ${note.author.name}</p>
        <hr>
    </div>
</#list>

</body>
</html>