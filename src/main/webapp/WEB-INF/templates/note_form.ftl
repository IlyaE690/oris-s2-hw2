<!DOCTYPE html>
<html>
    <head>
        <title>Note Form</title>
    </head>

    <body>
        <#if note.id??>
            <h1>Edit Note</h1>
        <#else>
            <h1>Create Note</h1>
        </#if>

        <#if note.id??>
        <form action="/notes/${note.id}/edit" method="post">
            <#else>
            <form action="/notes/create" method="post">
                </#if>
                <div>
                    <label>Title:</label><br>
                    <input type="text" name="title" value="${(note.title)!''}" required>
                </div>
                <br>

                <div>
                    <label>Content:</label><br>
                    <textarea name="content" rows="10" cols="50" required>${(note.content)!''}</textarea>
                </div>
                <br>

                <div>
                    <label>
                        <input type="checkbox" name="isPublic" value="true" <#if note.public?? && note.public>checked</#if>>
                        Public
                    </label>
                </div>
                <br>

                <button type="submit">Save</button>
                <a href="/notes">Cancel</a>
            </form>
        </form>
    </body>
</html>