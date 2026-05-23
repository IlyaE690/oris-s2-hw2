<!doctype html><html><head><meta charset="UTF-8"><title>My Messages</title></head><body>
<h2>Мои сообщения</h2>
<a href="/chat">Назад в чат</a>
<#if success??><p style="color:green;">${success}</p></#if>
<#if error??><p style="color:red;">${error}</p></#if>
<ul>
    <#list messages as m>
        <li>${m.sentAt}: ${m.content}
            <form action="/chat/${m.id}/delete" method="post" style="display:inline;"><button type="submit">Удалить</button></form>
        </li>
    </#list>
</ul>
</body></html>