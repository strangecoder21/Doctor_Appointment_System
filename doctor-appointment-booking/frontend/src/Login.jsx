import React,{useState} from 'react';
import {useNavigate} from 'react-router-dom';
import {message} from './api';
import {useAuth} from './auth';

export function Login(){
 const {signIn}=useAuth(); const navigate=useNavigate(); const [email,setEmail]=useState(''); const [password,setPassword]=useState(''); const [error,setError]=useState(''); const [busy,setBusy]=useState(false);
 async function submit(event){event.preventDefault();setBusy(true);setError('');try{await signIn(email,password);navigate('/',{replace:true})}catch(e){setError(message(e))}finally{setBusy(false)}}
 return <main className="login-page"><section className="login-card"><div className="brand-mark login-mark">✚</div><div className="eyebrow">WELCOME TO CAREWELL</div><h1>Your care, thoughtfully scheduled.</h1><p>Sign in to view our doctors, read patient experiences, and book your consultation.</p>{error&&<div className="alert" role="alert">{error}</div>}<form onSubmit={submit}><label>Email address<input type="email" value={email} onChange={e=>setEmail(e.target.value)} autoComplete="email" required placeholder="you@example.com"/></label><label>Password<input type="password" value={password} onChange={e=>setPassword(e.target.value)} autoComplete="current-password" required placeholder="Your password"/></label><button className="primary" disabled={busy}>{busy?'Signing in…':'Sign in'}</button></form><p className="login-hint">Demo access: <strong>patient@carewell.test</strong> / <strong>carewell123</strong></p></section></main>
}
