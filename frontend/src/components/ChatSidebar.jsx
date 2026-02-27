import { useState, useRef, useEffect } from 'react';
import { useMutation } from '@tanstack/react-query';
import toast from 'react-hot-toast';
import { chatAPI } from '../services/api';
import { Send, Trash2, Bot, User, Minimize2, Maximize2 } from 'lucide-react';
import '../styles/ChatSidebar.css';

function ChatSidebar({ onMinimizeChange }) {
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState('');
  const [sessionId, setSessionId] = useState(null);

  // Load minimized state from localStorage
  const [isMinimized, setIsMinimized] = useState(() => {
    const saved = localStorage.getItem('chatMinimized');
    return saved === 'true';
  });

  const messagesEndRef = useRef(null);

  const handleMinimizeToggle = () => {
    const newMinimizedState = !isMinimized;
    setIsMinimized(newMinimizedState);
    localStorage.setItem('chatMinimized', newMinimizedState.toString());
    if (onMinimizeChange) {
      onMinimizeChange(newMinimizedState);
    }
  };

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  // Notify parent of initial minimized state on mount
  useEffect(() => {
    if (onMinimizeChange) {
      onMinimizeChange(isMinimized);
    }
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  // Load chat history from localStorage on mount
  useEffect(() => {
    try {
      const storedMessages = localStorage.getItem('chatMessages');
      const storedSessionId = localStorage.getItem('chatSessionId');

      if (storedMessages && storedMessages !== 'undefined') {
        const parsedMessages = JSON.parse(storedMessages);
        const messagesWithDates = parsedMessages.map(msg => ({
          ...msg,
          timestamp: new Date(msg.timestamp)
        }));
        setMessages(messagesWithDates);
      }

      if (storedSessionId && storedSessionId !== 'null' && storedSessionId !== 'undefined') {
        setSessionId(storedSessionId);
      }
    } catch (error) {
      console.error('Error loading chat history:', error);
      localStorage.removeItem('chatMessages');
      localStorage.removeItem('chatSessionId');
    }
  }, []);

  // Save messages to localStorage whenever they change
  useEffect(() => {
    if (messages.length > 0) {
      localStorage.setItem('chatMessages', JSON.stringify(messages));
    }
  }, [messages]);

  // Save sessionId to localStorage whenever it changes
  useEffect(() => {
    if (sessionId) {
      localStorage.setItem('chatSessionId', sessionId);
    }
  }, [sessionId]);

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  const sendMessageMutation = useMutation({
    mutationFn: async (message) => {
      const response = await chatAPI.sendMessage(message, sessionId);
      return response.data;
    },
    onSuccess: (data) => {
      if (data.sessionId && !sessionId) {
        setSessionId(data.sessionId);
      }

      const assistantMessage = {
        role: 'assistant',
        content: data.message,
        timestamp: new Date(),
      };
      setMessages((prev) => [...prev, assistantMessage]);
    },
    onError: (error) => {
      toast.error(error.response?.data?.message || 'Failed to send message. Please try again.');
      const errorMessage = {
        role: 'assistant',
        content: 'Sorry, I encountered an error. Please try again.',
        timestamp: new Date(),
        isError: true
      };
      setMessages(prev => [...prev, errorMessage]);
    },
  });

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!input.trim()) return;

    const userMessage = {
      role: 'user',
      content: input,
      timestamp: new Date(),
    };

    setMessages((prev) => [...prev, userMessage]);
    sendMessageMutation.mutate(input);
    setInput('');
  };

  const handleClearChat = async () => {
    if (sessionId) {
      try {
        await chatAPI.clearSession(sessionId);
        toast.success('Chat cleared successfully!');
      } catch (error) {
        console.error('Error clearing session:', error);
        toast.error('Failed to clear chat session');
      }
    } else {
      toast.success('Chat cleared successfully!');
    }
    setMessages([]);
    setSessionId(null);
    localStorage.removeItem('chatMessages');
    localStorage.removeItem('chatSessionId');
  };

  return (
    <div className={`chat-sidebar ${isMinimized ? 'minimized' : ''}`}>
      <div className="chat-sidebar-header">
        <div className="chat-header-title">
          <Bot size={20} />
          <h3>AI Assistant</h3>
        </div>
        <div className="chat-header-actions">
          <button
            onClick={handleMinimizeToggle}
            className="icon-btn"
            title={isMinimized ? 'Maximize' : 'Minimize'}
          >
            {isMinimized ? <Maximize2 size={18} /> : <Minimize2 size={18} />}
          </button>
          {!isMinimized && (
            <button onClick={handleClearChat} className="icon-btn" title="Clear chat">
              <Trash2 size={18} />
            </button>
          )}
        </div>
      </div>

      {!isMinimized && (
        <>
          <div className="chat-sidebar-messages">
            {messages.length === 0 ? (
              <div className="chat-empty-state">
                <Bot size={48} />
                <p>Hi! I'm your AI assistant.</p>
                <p className="chat-empty-hint">Ask me to schedule appointments, add customers, or manage vehicles!</p>
              </div>
            ) : (
              messages.map((msg, index) => (
                <div key={index} className={`chat-message ${msg.role}`}>
                  <div className="message-icon">
                    {msg.role === 'user' ? <User size={16} /> : <Bot size={16} />}
                  </div>
                  <div className="message-content">
                    <p>{msg.content}</p>
                    <span className="message-time">
                      {msg.timestamp.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                    </span>
                  </div>
                </div>
              ))
            )}
            <div ref={messagesEndRef} />
          </div>

          <form onSubmit={handleSubmit} className="chat-sidebar-input">
            <input
              type="text"
              value={input}
              onChange={(e) => setInput(e.target.value)}
              placeholder="Type your message..."
              disabled={sendMessageMutation.isPending}
            />
            <button type="submit" disabled={sendMessageMutation.isPending || !input.trim()}>
              <Send size={18} />
            </button>
          </form>
        </>
      )}
    </div>
  );
}

export default ChatSidebar;

