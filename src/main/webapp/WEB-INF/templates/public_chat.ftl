<!doctype html><html><head><meta charset="UTF-8"><title>Public Chat</title></head><body>
<h2>Публичная история сообщений</h2>
<ul>
    <#list messages as m>
        <li><b>${m.author.name}</b> [${m.sentAt}]: ${m.content}</li>
    </#list>
</ul>
</body></html>