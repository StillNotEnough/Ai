class AIChat {
    constructor() {
        this.chatMessages = document.getElementById('chatMessages');
        this.chatInput = document.getElementById('chatInput');
        this.sendButton = document.getElementById('sendButton');
        this.clearButton = document.getElementById('clearButton');
        this.statusIndicator = document.getElementById('statusIndicator');

        this.isStreaming = false;
        this.currentStreamMessage = null;

        this.init();
    }

    init() {
        this.sendButton.addEventListener('click', () => this.sendMessage());
        this.clearButton.addEventListener('click', () => this.clearChat());

        this.chatInput.addEventListener('keydown', (e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                this.sendMessage();
            }
        });

        // Auto-resize textarea
        this.chatInput.addEventListener('input', () => {
            this.chatInput.style.height = 'auto';
            this.chatInput.style.height = Math.min(this.chatInput.scrollHeight, 150) + 'px';
        });

        this.updateStatus('Connected', true);
    }

    async sendMessage() {
        const message = this.chatInput.value.trim();
        if (!message || this.isStreaming) return;

        // Add user message
        this.addMessage(message, 'user');
        this.chatInput.value = '';
        this.chatInput.style.height = 'auto';

        this.setStreaming(true);
        this.showTypingIndicator();

        try {
            await this.streamAIResponse(message);
        } catch (error) {
            console.error('Error streaming AI response:', error);
            this.removeTypingIndicator();
            this.addMessage('Sorry, there was an error processing your request. Please try again.', 'assistant');
            this.updateStatus('Disconnected', false);
        } finally {
            this.setStreaming(false);
        }
    }

    async sendNonStreamMessage() {
        const message = this.chatInput.value.trim();
        if (!message || this.isStreaming) return;

        // Add user message
        this.addMessage(message, 'user');
        this.chatInput.value = '';
        this.chatInput.style.height = 'auto';

        this.setStreaming(true);
        this.showTypingIndicator();

        try {
            const response = await fetch('/api/chat/ask', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ message: message })
            });

            this.removeTypingIndicator();

            if (!response.ok) {
                throw new Error(`HTTP ${response.status}: ${response.statusText}`);
            }

            const aiResponse = await response.text();
            this.addMessage(aiResponse, 'assistant');
            this.updateStatus('Connected', true);
        } catch (error) {
            console.error('Error getting AI response:', error);
            this.removeTypingIndicator();
            this.addMessage('Sorry, there was an error processing your request. Please try again.', 'assistant');
            this.updateStatus('Disconnected', false);
        } finally {
            this.setStreaming(false);
        }
    }

    async streamAIResponse(question) {
        const url = `/api/chat/ask-stream`;

        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ message: question })
            });

            if (!response.ok) {
                throw new Error(`HTTP ${response.status}: ${response.statusText}`);
            }

            this.updateStatus('Streaming...', true);
            const reader = response.body.getReader();
            const decoder = new TextDecoder();

            // Remove typing indicator and create new message container
            this.removeTypingIndicator();
            this.currentStreamMessage = this.createStreamMessage();

            let buffer = '';

            while (true) {
                const { done, value } = await reader.read();

                if (done) break;

                buffer += decoder.decode(value, { stream: true });

                // Process complete lines
                const lines = buffer.split('\n');
                buffer = lines.pop() || ''; // Keep incomplete line in buffer

                for (const line of lines) {
                    if (line.startsWith('data: ')) {
                        const data = line.slice(6).trim();
                        if (data && data !== '[DONE]') {
                            this.appendToStreamMessage(data);
                        }
                    }
                }
            }

            // Process any remaining buffer
            if (buffer.trim()) {
                const lines = buffer.split('\n');
                for (const line of lines) {
                    if (line.startsWith('data: ')) {
                        const data = line.slice(6).trim();
                        if (data && data !== '[DONE]') {
                            this.appendToStreamMessage(data);
                        }
                    } else if (line.trim()) {
                        // Handle case where data doesn't have 'data: ' prefix
                        this.appendToStreamMessage(line.trim());
                    }
                }
            }

            this.finalizeStreamMessage();
            this.updateStatus('Connected', true);

        } catch (error) {
            console.error('Streaming error:', error);
            this.updateStatus('Error', false);
            throw error;
        }
    }

    addMessage(text, sender) {
        const messageDiv = document.createElement('div');
        messageDiv.className = `message ${sender}`;

        const avatar = document.createElement('div');
        avatar.className = 'message-avatar';
        avatar.innerHTML = sender === 'user' ? '<i class="fas fa-user"></i>' : '<i class="fas fa-robot"></i>';

        const content = document.createElement('div');
        content.className = 'message-content';

        const textDiv = document.createElement('div');
        textDiv.className = 'message-text';
        textDiv.textContent = text;

        content.appendChild(textDiv);
        messageDiv.appendChild(avatar);
        messageDiv.appendChild(content);

        this.chatMessages.appendChild(messageDiv);
        this.scrollToBottom();

        return messageDiv;
    }

    createStreamMessage() {
        const messageDiv = document.createElement('div');
        messageDiv.className = 'message assistant';

        const avatar = document.createElement('div');
        avatar.className = 'message-avatar';
        avatar.innerHTML = '<i class="fas fa-robot"></i>';

        const content = document.createElement('div');
        content.className = 'message-content';

        const textDiv = document.createElement('div');
        textDiv.className = 'message-text';
        textDiv.textContent = '';

        content.appendChild(textDiv);
        messageDiv.appendChild(avatar);
        messageDiv.appendChild(content);

        this.chatMessages.appendChild(messageDiv);
        this.scrollToBottom();

        return textDiv;
    }

    appendToStreamMessage(token) {
        if (this.currentStreamMessage) {
            this.currentStreamMessage.textContent += token;
            this.scrollToBottom();
        }
    }

    finalizeStreamMessage() {
        this.currentStreamMessage = null;
    }

    showTypingIndicator() {
        const messageDiv = document.createElement('div');
        messageDiv.className = 'message assistant typing-message';
        messageDiv.id = 'typingIndicator';

        const avatar = document.createElement('div');
        avatar.className = 'message-avatar';
        avatar.innerHTML = '<i class="fas fa-robot"></i>';

        const content = document.createElement('div');
        content.className = 'message-content';

        const typingDiv = document.createElement('div');
        typingDiv.className = 'typing-indicator';
        typingDiv.innerHTML = `
            AI is thinking
            <div class="typing-dots">
                <div class="typing-dot"></div>
                <div class="typing-dot"></div>
                <div class="typing-dot"></div>
            </div>
        `;

        content.appendChild(typingDiv);
        messageDiv.appendChild(avatar);
        messageDiv.appendChild(content);

        this.chatMessages.appendChild(messageDiv);
        this.scrollToBottom();
    }

    removeTypingIndicator() {
        const typingIndicator = document.getElementById('typingIndicator');
        if (typingIndicator) {
            typingIndicator.remove();
        }
    }

    setStreaming(streaming) {
        this.isStreaming = streaming;
        this.sendButton.disabled = streaming;
        this.sendButton.innerHTML = streaming
            ? '<i class="fas fa-spinner fa-spin"></i> Sending...'
            : '<i class="fas fa-paper-plane"></i> Send';
    }

    updateStatus(text, connected) {
        this.statusIndicator.textContent = text;
        this.statusIndicator.className = `status-indicator ${connected ? '' : 'disconnected'}`;
    }

    clearChat() {
        this.chatMessages.innerHTML = `
            <div class="message assistant">
                <div class="message-avatar">
                    <i class="fas fa-robot"></i>
                </div>
                <div class="message-content">
                    <div class="message-text">Hello! I'm your AI assistant. How can I help you today?</div>
                </div>
            </div>
        `;
    }

    scrollToBottom() {
        this.chatMessages.scrollTop = this.chatMessages.scrollHeight;
    }
}

// Initialize the chat when the page loads
document.addEventListener('DOMContentLoaded', () => {
    new AIChat();
});