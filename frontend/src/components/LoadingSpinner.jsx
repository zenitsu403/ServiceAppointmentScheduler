import './LoadingSpinner.css';

function LoadingSpinner({ size = 'medium', fullScreen = false }) {
  const sizeClasses = {
    small: 'spinner-small',
    medium: 'spinner-medium',
    large: 'spinner-large'
  };

  if (fullScreen) {
    return (
      <div className="loading-fullscreen">
        <div className={`spinner ${sizeClasses[size]}`}></div>
        <p className="loading-text">Loading...</p>
      </div>
    );
  }

  return <div className={`spinner ${sizeClasses[size]}`}></div>;
}

export default LoadingSpinner;

