import React,{createContext,useContext,useEffect,useState} from 'react';
import {api,clearAuthSession,getAuthSession,setAuthSession} from './api';

const AuthContext=createContext(null);
export function AuthProvider({children}){
 const [session,setSession]=useState(getAuthSession);
 useEffect(()=>{const expire=()=>{clearAuthSession();setSession(null)};window.addEventListener('auth-expired',expire);return()=>window.removeEventListener('auth-expired',expire)},[]);
 async function signIn(email,password){const next=(await api.post('/auth/login',{email,password})).data;setAuthSession(next);setSession(next);return next}
 async function signOut(){const current=getAuthSession();try{if(current?.refreshToken)await api.post('/auth/logout',{refreshToken:current.refreshToken})}finally{clearAuthSession();setSession(null)}}
 return <AuthContext.Provider value={{session,user:session?.user||null,signIn,signOut}}>{children}</AuthContext.Provider>;
}
export function useAuth(){return useContext(AuthContext)}
