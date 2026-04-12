/**
 * Production default: Gateway on the host (same as docker-compose published port).
 * Docker build replaces this URL via sed (see Dockerfile `API_URL` build-arg).
 */
export const environment = {
  production: true,
  apiUrl: 'http://localhost:8080',
};
