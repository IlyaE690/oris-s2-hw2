<!doctype html>
<html>
<head><meta charset="UTF-8"><title>Chat</title></head>
<body>
<h2>Общий чат</h2>
<p>Вы вошли как: <b>${username}</b></p>
<a href="/chat/my">Мои сообщения</a> | <a href="/chat/public">Публичная история</a>
<div>
    <input type="text" id="message" placeholder="Введите сообщение"/>
    <button onclick="sendMessage()">Отправить</button>
</div>
<ul id="messages">
    <#list messages as m>
        <li><b>${m.author.name}</b> [${m.sentAt}]: ${m.content}</li>
    </#list>
</ul>
<script src="https://cdn.jsdelivr.net/npm/sockjs-client@1/dist/sockjs.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/stompjs@2.3.3/lib/stomp.min.js"></script>
<script>
    let stompClient = null;
    function connect() {
        const socket = new SockJS('/ws');
        stompClient = Stomp.over(socket);
        stompClient.connect({}, function() {
            stompClient.subscribe('/topic/messages', function(message) {
                const m = JSON.parse(message.body);
                const li = document.createElement('li');
                li.innerHTML = '<b>' + m.author.name + '</b> [' + m.sentAt + ']: ' + m.content;
                document.getElementById('messages').appendChild(li);
            });
        });
    }
    function sendMessage() {
        const content = document.getElementById('message').value;
        if (!content || !stompClient) return;
        stompClient.send('/app/send', {}, JSON.stringify({content: content}));
        document.getElementById('message').value = '';
    }
    connect();
</script>
</body>
</html>