
 const oidcConfig = {
  authority: 'http://localhost:9000',
  client_id: 'frontend-client',
  redirect_uri: window.location.origin + '/callback',
  response_type: 'code',
  scope: 'openid profile',
  post_logout_redirect_uri: 'http://localhost:5173'
};
 export default oidcConfig;