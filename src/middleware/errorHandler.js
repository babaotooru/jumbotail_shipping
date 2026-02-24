/**
 * Global Error Handling Middleware
 * Catches all errors thrown in controllers/services and formats a consistent JSON response.
 */

const { AppError } = require('../utils/errors');

// eslint-disable-next-line no-unused-vars
function errorHandler(err, req, res, next) {
  // Log error details (in production, use a logger like Winston)
  console.error(`[${new Date().toISOString()}] ERROR: ${err.message}`);

  // If it's our own AppError (NotFoundError, ValidationError, etc.)
  if (err instanceof AppError) {
    return res.status(err.statusCode).json({
      success: false,
      error: err.message,
      errorType: err.name,
    });
  }

  // If it's an express JSON parse error
  if (err.type === 'entity.parse.failed') {
    return res.status(400).json({
      success: false,
      error: 'Invalid JSON in request body.',
      errorType: 'ParseError',
    });
  }

  // Unknown / unhandled errors - don't leak internals
  return res.status(500).json({
    success: false,
    error: 'An unexpected error occurred. Please try again later.',
    errorType: 'InternalServerError',
  });
}

module.exports = errorHandler;
