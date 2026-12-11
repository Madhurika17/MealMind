/**
 * Production configuration (used by `ng build`).
 *
 * apiUrl is relative so the browser calls the API on the same origin as the frontend.
 * The static host forwards /api/* to the backend (see public/_redirects), which also avoids CORS.
 * If you host the API on a different domain without a proxy, set the full URL instead,
 * e.g. 'https://mealmind-api.onrender.com/api/v1', and add the frontend origin to CORS_ALLOWED_ORIGINS.
 */
export const environment = {
  production: true,
  apiUrl: '/api/v1'
};
