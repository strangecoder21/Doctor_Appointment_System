import axios from 'axios';
export const api=axios.create({baseURL:import.meta.env.VITE_API_URL || '/api',timeout:15000});
export const message=e=>e.response?.data?.message || 'Unable to connect. Please try again.';

const SESSION_KEY='carewell-auth';
export function getAuthSession(){try{return JSON.parse(localStorage.getItem(SESSION_KEY)||'null')}catch{return null}}
export function setAuthSession(session){localStorage.setItem(SESSION_KEY,JSON.stringify(session))}
export function clearAuthSession(){localStorage.removeItem(SESSION_KEY)}

api.interceptors.request.use(config=>{
 const session=getAuthSession();
 if(session?.accessToken) config.headers.Authorization='Bearer '+session.accessToken;
 return config;
});
let refreshRequest=null;
api.interceptors.response.use(response=>response,async error=>{
 const original=error.config;
 if(error.response?.status!==401 || original?._retry || original?.url?.includes('/auth/')) return Promise.reject(error);
 const session=getAuthSession();
 if(!session?.refreshToken){clearAuthSession();window.dispatchEvent(new Event('auth-expired'));return Promise.reject(error)}
 original._retry=true;
 try {
  refreshRequest ||= axios.post(`${api.defaults.baseURL}/auth/refresh`,{refreshToken:session.refreshToken});
  const refreshed=(await refreshRequest).data; refreshRequest=null; setAuthSession(refreshed);
  original.headers.Authorization='Bearer '+refreshed.accessToken;
  return api(original);
 } catch(refreshError) { refreshRequest=null; clearAuthSession(); window.dispatchEvent(new Event('auth-expired')); return Promise.reject(refreshError); }
});
