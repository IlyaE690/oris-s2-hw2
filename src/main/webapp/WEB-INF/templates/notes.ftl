<!DOCTYPE html>
<html>
<head>
    <title>My Notes</title>
</head>
<body>
<h1>My Notes</h1>

<a href="/notes/create">Create New Note</a>

<#list notes as note>
    <div>
        <h3>${note.title}</h3>
        <p>${note.content}</p>
        <#if note.public>
            <p>Public</p>
        <#else>
            <p>Private</p>
        </#if>
        <a href="/notes/${note.id}/edit">Edit</a>
        <form action="/notes/${note.id}/delete" method="post" style="display: inline;">
            <button type="submit">Delete</button>
        </form>
        <hr>
    </div>
</#list>

</body>
</html>