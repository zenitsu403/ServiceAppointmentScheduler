#!/bin/bash

# Backend Setup Script for Tekion Scheduler
# This script helps you set up the backend environment

set -e

echo "🚀 Tekion Scheduler - Backend Setup"
echo "===================================="
echo ""

# Check Java
echo "📋 Checking prerequisites..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
    echo "✅ Java $JAVA_VERSION found"
    if [ "$JAVA_VERSION" -lt 17 ]; then
        echo "⚠️  Warning: Java 17+ recommended (you have Java $JAVA_VERSION)"
    fi
else
    echo "❌ Java not found. Please install Java 17+"
    exit 1
fi

# Check Maven
if command -v mvn &> /dev/null; then
    MVN_VERSION=$(mvn -version | head -n 1 | awk '{print $3}')
    echo "✅ Maven $MVN_VERSION found"
else
    echo "❌ Maven not found. Please install Maven 3.9+"
    exit 1
fi

# Check Ollama
if command -v ollama &> /dev/null; then
    OLLAMA_VERSION=$(ollama --version | awk '{print $3}')
    echo "✅ Ollama $OLLAMA_VERSION found"
else
    echo "⚠️  Ollama not found. Install from https://ollama.ai"
fi

echo ""
echo "🔧 Setting up environment..."

# Check if .env exists
if [ ! -f .env ]; then
    echo "📝 Creating .env file from template..."
    cp .env.example .env
    echo "✅ .env file created"
    echo ""
    echo "⚠️  IMPORTANT: Edit backend/.env with your Supabase credentials!"
    echo ""
    echo "You need to:"
    echo "1. Go to https://supabase.com and create a project"
    echo "2. Get your database connection string"
    echo "3. Update DB_URL, DB_USERNAME, DB_PASSWORD in .env"
    echo ""
    read -p "Press Enter when you've updated .env file..."
else
    echo "✅ .env file already exists"
fi

# Set JAVA_HOME to Java 17
echo ""
echo "🔧 Setting JAVA_HOME to Java 17..."
export JAVA_HOME=$(/usr/libexec/java_home -v 17 2>/dev/null || echo $JAVA_HOME)
echo "✅ JAVA_HOME=$JAVA_HOME"

# Load environment variables
echo ""
echo "🔧 Loading environment variables..."
if [ -f .env ]; then
    export $(cat .env | grep -v '^#' | xargs)
    echo "✅ Environment variables loaded"
fi

# Check Ollama service
echo ""
echo "🤖 Checking Ollama service..."
if curl -s http://localhost:11434/api/tags > /dev/null 2>&1; then
    echo "✅ Ollama is running"
    
    # Check if llama3.1:8b is available
    if ollama list | grep -q "llama3.1:8b"; then
        echo "✅ llama3.1:8b model found"
    else
        echo "⚠️  llama3.1:8b model not found"
        read -p "Download llama3.1:8b model? (y/n) " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            ollama pull llama3.1:8b
        fi
    fi
else
    echo "⚠️  Ollama is not running"
    echo "Start it with: ollama serve"
fi

# Build the project
echo ""
echo "🔨 Building the project..."
mvn clean compile

if [ $? -eq 0 ]; then
    echo "✅ Build successful!"
else
    echo "❌ Build failed. Check errors above."
    exit 1
fi

echo ""
echo "✅ Setup complete!"
echo ""
echo "📝 Next steps:"
echo "1. Ensure Supabase credentials are configured in .env"
echo "2. Start Ollama: ollama serve (in another terminal)"
echo "3. Run the application: mvn spring-boot:run"
echo ""
echo "📚 For detailed instructions, see BACKEND_SETUP_INSTRUCTIONS.md"
echo ""

