const chatBox = document.getElementById('chat-box');
const userInput = document.getElementById('user-input');
const sendButton = document.getElementById('send-button');

// Настройка marked для обработки markdown
marked.setOptions({
    highlight: function(code, lang) {
        if (lang && hljs.getLanguage(lang)) {
            return hljs.highlight(code, { language: lang }).value;
        } else {
            return hljs.highlightAuto(code).value;
        }
    },
    breaks: true,
    gfm: true
});

function appendMessage(role, html) {
    const div = document.createElement('div');
    div.className = `message ${role}`;
    div.innerHTML = html;
    chatBox.appendChild(div);
    chatBox.scrollTop = chatBox.scrollHeight;

    // Добавим кнопки "copy" к каждому <pre>
    div.querySelectorAll('pre code').forEach((block) => {
        hljs.highlightElement(block);

        const pre = block.parentElement;
        const button = document.createElement('button');
        button.className = 'copy-button';
        button.innerHTML = '<i class="fas fa-copy"></i> Copy';
        button.onclick = () => {
            navigator.clipboard.writeText(block.textContent);
            button.innerHTML = '<i class="fas fa-check"></i> Copied!';
            setTimeout(() => button.innerHTML = '<i class="fas fa-copy"></i> Copy', 2000);
        };
        pre.appendChild(button);
    });
}

function showTypingIndicator() {
    const typingIndicator = document.createElement('div');
    typingIndicator.className = 'message bot';
    typingIndicator.id = 'typing-indicator';
    typingIndicator.innerHTML = `
        <div class="loading">
            <div class="typing-indicator"></div>
            <div class="typing-indicator"></div>
            <div class="typing-indicator"></div>
        </div>
    `;
    chatBox.appendChild(typingIndicator);
    chatBox.scrollTop = chatBox.scrollHeight;
    return typingIndicator;
}

function removeTypingIndicator() {
    const typingIndicator = document.getElementById('typing-indicator');
    if (typingIndicator) {
        typingIndicator.remove();
    }
}

function sendMessage() {
    const message = userInput.value.trim();
    if (!message) return;

    // Добавляем сообщение пользователя в чат
    appendMessage('user', marked.parse(message));
    
    // Очищаем поле ввода и блокируем его на время запроса
    userInput.value = '';
    userInput.disabled = true;
    sendButton.disabled = true;
    
    // Показываем индикатор набора текста
    const typingIndicator = showTypingIndicator();

    // Создаем EventSource для получения потоковых данных
    const eventSource = new EventSource(`/api/chat/ask-stream?question=${encodeURIComponent(message)}`);

    let rawMarkdown = '';

    eventSource.onmessage = function(event) {
        // Скрываем индикатор набора текста при получении первого сообщения
        removeTypingIndicator();
        
        // Добавляем полученные данные к общему тексту
        rawMarkdown += event.data;
        
        // Проверяем, существует ли уже сообщение бота
        let botMessage = document.getElementById('bot-message');
        if (!botMessage) {
            // Создаем новое сообщение бота, если его еще нет
            const botDiv = document.createElement('div');
            botDiv.className = 'message bot';
            botDiv.id = 'bot-message';
            chatBox.appendChild(botDiv);
            botMessage = botDiv;
        }
        
        // Обновляем содержимое сообщения бота
        botMessage.innerHTML = marked.parse(rawMarkdown);
        
        // Добавляем кнопки копирования для кода
        botMessage.querySelectorAll('pre code').forEach((block) => {
            if (!block.parentElement.querySelector('.copy-button')) {
                hljs.highlightElement(block);
                
                const button = document.createElement('button');
                button.className = 'copy-button';
                button.innerHTML = '<i class="fas fa-copy"></i> Copy';
                button.onclick = () => {
                    navigator.clipboard.writeText(block.textContent);
                    button.innerHTML = '<i class="fas fa-check"></i> Copied!';
                    setTimeout(() => button.innerHTML = '<i class="fas fa-copy"></i> Copy', 2000);
                };
                block.parentElement.appendChild(button);
            }
        });
        
        // Прокручиваем чат вниз
        chatBox.scrollTop = chatBox.scrollHeight;
    };

    eventSource.onerror = function(event) {
        removeTypingIndicator();
        
        let botMessage = document.getElementById('bot-message');
        if (!botMessage) {
            const botDiv = document.createElement('div');
            botDiv.className = 'message bot';
            botDiv.id = 'bot-message';
            chatBox.appendChild(botDiv);
            botMessage = botDiv;
        }
        
        if (event.eventPhase === EventSource.CLOSED) {
            // Соединение закрыто, это нормально для завершения потока
            eventSource.close();
        } else {
            // Произошла ошибка
            console.error('Error with SSE stream:', event);
            botMessage.innerHTML += '<p><i class="fas fa-exclamation-circle"></i> Sorry, I encountered an error while processing your request.</p>';
            eventSource.close();
        }
        
        // Разблокируем поле ввода
        userInput.disabled = false;
        sendButton.disabled = false;
        userInput.focus();
    };

    eventSource.addEventListener('end', function() {
        // Закрываем соединение и разблокируем поле ввода
        eventSource.close();
        userInput.disabled = false;
        sendButton.disabled = false;
        userInput.focus();
    });
}

// Обработчик нажатия кнопки отправки
sendButton.addEventListener('click', sendMessage);

// Обработчик нажатия клавиши Enter в поле ввода
userInput.addEventListener('keypress', function(e) {
    if (e.key === 'Enter' && !e.shiftKey) {
        e.preventDefault();
        sendMessage();
    }
});

// Фокус на поле ввода при загрузке страницы
window.addEventListener('load', () => {
    userInput.focus();
});