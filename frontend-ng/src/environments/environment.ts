/**
 * Development environment (ng serve + proxy.conf.json).
 * API calls use relative `/api` paths proxied to the backend.
 */
export const environment = {
  production: false,
  /** Backend API origin; empty string = same origin / dev proxy */
  apiBaseUrl: '',
  appName: 'AI Job Hunter',
  featureInterviewIntelligence: true,
};
