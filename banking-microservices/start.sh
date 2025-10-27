#!/bin/bash

# Banking Microservices Startup Script
# نویسنده: MiniMax Agent

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to check if port is available
check_port() {
    if lsof -Pi :$1 -sTCP:LISTEN -t >/dev/null ; then
        return 0
    else
        return 1
    fi
}

# Function to start a service
start_service() {
    local service_name=$1
    local port=$2
    local module=$3
    
    print_status "Starting $service_name on port $port..."
    
    if check_port $port; then
        print_warning "Port $port is already in use. $service_name may already be running."
        return 1
    fi
    
    # Start the service in background
    mvn spring-boot:run -pl $module > "logs/$service_name.log" 2>&1 &
    local pid=$!
    
    # Save PID for later cleanup
    echo $pid > "logs/$service_name.pid"
    
    # Wait a bit for service to start
    sleep 5
    
    if check_port $port; then
        print_success "$service_name started successfully (PID: $pid)"
        return 0
    else
        print_error "$service_name failed to start"
        return 1
    fi
}

# Function to stop all services
stop_all_services() {
    print_status "Stopping all services..."
    
    if [ -d "logs" ]; then
        for pidfile in logs/*.pid; do
            if [ -f "$pidfile" ]; then
                local service_name=$(basename "$pidfile" .pid)
                local pid=$(cat "$pidfile")
                if kill -0 $pid 2>/dev/null; then
                    print_status "Stopping $service_name (PID: $pid)"
                    kill $pid
                    rm -f "$pidfile"
                fi
            fi
        done
    fi
    
    print_success "All services stopped"
}

# Function to check service status
check_status() {
    print_status "Checking service status..."
    
    local services=("discovery-server:8761" "api-gateway:8080" "customer-service:8081" 
                   "account-service:8082" "transaction-service:8083" "notification-service:8084")
    
    for service_port in "${services[@]}"; do
        IFS=':' read -r service port <<< "$service_port"
        if check_port $port; then
            print_success "$service is running on port $port"
        else
            print_warning "$service is not running on port $port"
        fi
    done
}

# Function to show logs
show_logs() {
    local service=$1
    if [ -f "logs/$service.log" ]; then
        echo "=== Logs for $service ==="
        tail -f "logs/$service.log"
    else
        print_error "No logs found for $service"
    fi
}

# Function to display help
show_help() {
    echo "Banking Microservices Startup Script"
    echo ""
    echo "Usage: $0 [COMMAND]"
    echo ""
    echo "Commands:"
    echo "  start       Start all services"
    echo "  start-one   Start services one by one"
    echo "  stop        Stop all services"
    echo "  restart     Restart all services"
    echo "  status      Check service status"
    echo "  logs [SERVICE] Show logs for a service"
    echo "  health      Check health endpoints"
    echo "  test        Run tests"
    echo "  docker      Start with Docker Compose"
    echo "  help        Show this help"
    echo ""
    echo "Services will be started in this order:"
    echo "1. Discovery Server (8761)"
    echo "2. API Gateway (8080)"
    echo "3. Customer Service (8081)"
    echo "4. Account Service (8082)"
    echo "5. Transaction Service (8083)"
    echo "6. Notification Service (8084)"
}

# Function to check health endpoints
check_health() {
    print_status "Checking health endpoints..."
    
    local endpoints=("8081/actuator/health" "8082/actuator/health" "8083/actuator/health" "8084/actuator/health")
    
    for endpoint in "${endpoints[@]}"; do
        local port=${endpoint%/*}
        local path=${endpoint#*/}
        if curl -s "http://localhost:$endpoint" >/dev/null; then
            print_success "Service on port $port is healthy"
        else
            print_warning "Service on port $port is not responding"
        fi
    done
}

# Create logs directory if it doesn't exist
mkdir -p logs

# Main script logic
case "${1:-help}" in
    "start")
        print_status "Starting all Banking Microservices..."
        
        # Check prerequisites
        if ! command_exists mvn; then
            print_error "Maven is not installed. Please install Maven first."
            exit 1
        fi
        
        if ! command_exists java; then
            print_error "Java is not installed. Please install Java 17+ first."
            exit 1
        fi
        
        print_success "Prerequisites check passed"
        
        # Start services
        start_service "discovery-server" 8761 "discovery-server"
        sleep 5
        
        start_service "api-gateway" 8080 "api-gateway"
        sleep 5
        
        start_service "customer-service" 8081 "customer-service"
        sleep 3
        
        start_service "account-service" 8082 "account-service"
        sleep 3
        
        start_service "transaction-service" 8083 "transaction-service"
        sleep 3
        
        start_service "notification-service" 8084 "notification-service"
        
        print_success "All services started!"
        print_status "Eureka Dashboard: http://localhost:8761"
        print_status "API Gateway: http://localhost:8080"
        ;;
        
    "start-one")
        print_status "Starting services one by one..."
        print_status "Press Ctrl+C to skip to next service"
        
        start_service "discovery-server" 8761 "discovery-server"
        read -p "Press Enter to continue with API Gateway..."
        
        start_service "api-gateway" 8080 "api-gateway"
        read -p "Press Enter to continue with Customer Service..."
        
        start_service "customer-service" 8081 "customer-service"
        read -p "Press Enter to continue with Account Service..."
        
        start_service "account-service" 8082 "account-service"
        read -p "Press Enter to continue with Transaction Service..."
        
        start_service "transaction-service" 8083 "transaction-service"
        read -p "Press Enter to continue with Notification Service..."
        
        start_service "notification-service" 8084 "notification-service"
        
        print_success "All services started!"
        ;;
        
    "stop")
        stop_all_services
        ;;
        
    "restart")
        stop_all_services
        sleep 3
        $0 start
        ;;
        
    "status")
        check_status
        ;;
        
    "logs")
        if [ -n "$2" ]; then
            show_logs "$2"
        else
            print_status "Available services for logs:"
            ls logs/*.log 2>/dev/null | sed 's/logs\///' | sed 's/\.log$//' || print_warning "No logs found"
        fi
        ;;
        
    "health")
        check_health
        ;;
        
    "test")
        print_status "Running tests..."
        mvn test
        ;;
        
    "docker")
        print_status "Starting with Docker Compose..."
        if command_exists docker && command_exists docker-compose; then
            docker-compose up -d
            print_success "Services started with Docker"
            print_status "Use 'docker-compose logs -f' to view logs"
        else
            print_error "Docker or Docker Compose is not installed"
        fi
        ;;
        
    "help"|*)
        show_help
        ;;
esac