
 const oidcConfig = {
  authority: 'http://localhost:9000',
  client_id: 'frontend-client',
  redirect_uri: window.location.origin + '/callback',
  response_type: 'code',
  scope: 'openid profile',
};
 export default oidcConfig;