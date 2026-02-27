import { useState, useRef, useEffect } from 'react';
import { useMutation } from '@tanstack/react-query';
import toast from 'react-hot-toast';
import { chatAPI } from '../services/api';
import Layout from '../components/Layout';
import { Send, Trash2, Bot, User } from 'lucide-react';
import '../styles/Chat.css';

function Chat() {
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState('');
  const [sessionId, setSessionId] = useState(null);
  const messagesEndRef = useRef(null);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  // Load chat history from localStorage on mount
  useEffect(() => {
    try {
      const storedMessages = localStorage.getItem('chatMessages');
      const storedSessionId = localStorage.getItem('chatSessionId');

      if (storedMessages && storedMessages !== 'undefined') {
        const parsedMessages = JSON.parse(storedMessages);
        // Convert timestamp strings back to Date objects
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
      // Clear corrupted data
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
    mutationFn: (message) => chatAPI.sendMessage(message, sessionId),
    onSuccess: (response) => {
      const aiMessage = {
        role: 'assistant',
        content: response.data.message,
        timestamp: new Date()
      };
      setMessages(prev => [...prev, aiMessage]);
      
      // Store session ID if this is the first message
      if (!sessionId && response.data.sessionId) {
        setSessionId(response.data.sessionId);
      }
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
    }
  });

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!input.trim()) return;

    // Add user message to chat
    const userMessage = {
      role: 'user',
      content: input,
      timestamp: new Date()
    };
    setMessages(prev => [...prev, userMessage]);
    
    // Send to API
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
    // Clear localStorage
    localStorage.removeItem('chatMessages');
    localStorage.removeItem('chatSessionId');
  };

  const formatTime = (date) => {
    return new Date(date).toLocaleTimeString('en-US', {
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  return (
    <Layout>
      <div className="chat-container">
        <div className="chat-header">
          <div>
            <h1>AI Assistant</h1>
            <p>Ask me anything about scheduling, customers, or vehicles</p>
          </div>
          <button onClick={handleClearChat} className="btn-secondary">
            <Trash2 size={20} />
            Clear Chat
          </button>
        </div>

        <div className="chat-messages">
          {messages.length === 0 ? (
            <div className="chat-welcome">
              <Bot size={48} />
              <h2>Welcome to AI Assistant</h2>
              <p>I can help you with:</p>
              <ul>
                <li>Scheduling appointments</li>
                <li>Finding customer information</li>
                <li>Vehicle service recommendations</li>
                <li>General service center questions</li>
              </ul>
            </div>
          ) : (
            messages.map((message, index) => (
              <div
                key={index}
                className={`message ${message.role} ${message.isError ? 'error' : ''}`}
              >
                <div className="message-icon">
                  {message.role === 'user' ? <User size={20} /> : <Bot size={20} />}
                </div>
                <div className="message-content">
                  <p>{message.content}</p>
                  <span className="message-time">{formatTime(message.timestamp)}</span>
                </div>
              </div>
            ))
          )}
          {sendMessageMutation.isPending && (
            <div className="message assistant loading">
              <div className="message-icon">
                <Bot size={20} />
              </div>
              <div className="message-content">
                <div className="typing-indicator">
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
              </div>
            </div>
          )}
          <div ref={messagesEndRef} />
        </div>

        <form onSubmit={handleSubmit} className="chat-input-form">
          <input
            type="text"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Type your message..."
            disabled={sendMessageMutation.isPending}
          />
          <button
            type="submit"
            disabled={!input.trim() || sendMessageMutation.isPending}
            className="btn-primary"
          >
            <Send size={20} />
          </button>
        </form>
      </div>
    </Layout>
  );
}

export default Chat;

