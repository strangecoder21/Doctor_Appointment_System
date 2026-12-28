import React from 'react';
import { Link } from 'react-router-dom';
function CareIllustration() {
 return <svg className="care-art" viewBox="0 0 500 390" role="img" aria-label="Illustration of a doctor in a calm clinic">
 <defs>
  <linearGradient id="room" x2="1" y2="1"><stop stopColor="#cde8d6"/><stop offset="1" stopColor="#93cbb3"/></linearGradient>
  <linearGradient id="coat" x2=".8" y2="1"><stop stopColor="#ffffff"/><stop offset="1" stopColor="#d6e8e1"/></linearGradient>
  <linearGradient id="skin" x2="1" y2="1"><stop stopColor="#d99872"/><stop offset="1" stopColor="#ae694c"/></linearGradient>
  <clipPath id="scene"><rect x="18" y="14" width="464" height="360" rx="100"/></clipPath>
 </defs>
 <g clipPath="url(#scene)">
 <rect x="18" y="14" width="464" height="360" fill="url(#room)"/>
 <path d="M44 220V115a78 78 0 0 1 156 0v105Z" fill="#e7f3df"/>
 <path d="M54 213V116a68 68 0 0 1 136 0v97M122 47v166M55 132h134" fill="none" stroke="#aed4ba" strokeWidth="5"/>
 <circle cx="153" cy="86" r="17" fill="#f4d58e"/>
 <path d="M57 193q38-45 72-15t62-11v46H57Z" fill="#a5caa8"/>
 <path d="M390 288q4-67 38-112M396 263q-31-28-33-57 29 4 36 41M406 244q5-46 38-53-2 29-38 53M414 218q-9-34 7-55 17 22-7 55M395 276q27-32 56-27-16 27-56 27" fill="#5b9c7e" stroke="#4a896e" strokeWidth="3"/>
 <path d="M376 276h48l-7 47h-35Z" fill="#b7825c"/>
 <path d="M20 333q120-22 238-6t225-4v65H20Z" fill="#80b59e"/>
 <path d="M160 370q4-91 46-119 21-16 48-20l53 2q56 9 76 48 13 28 23 89Z" fill="url(#coat)"/>
 <path d="M243 235l24 92 37-91-22-13Z" fill="#438f80"/>
 <path d="M246 201l-3 40q15 24 36 25 18-11 27-32l-12-43Z" fill="url(#skin)"/>
 <path d="M223 126q-2-50 37-60 39-14 69 18 24 23 15 81l-17 37-99-14Z" fill="#263c39"/>
 <path d="M230 132q-11-7-14 9-3 17 17 25M322 132q17-8 17 10t-17 22" fill="#bd7956"/>
 <path d="M231 122q7-39 42-43 40-1 53 38l-3 51q-4 41-43 54-33-3-48-41Z" fill="url(#skin)"/>
 <path d="M229 132q-13-43 15-61 37-27 76 0 22 17 21 54-12-13-23-32-25 28-89 39Z" fill="#263c39"/>
 <path d="M242 139q10-7 22-2m24 0q12-5 23 2" stroke="#604238" strokeWidth="3" fill="none" strokeLinecap="round"/>
 <path d="M250 149h5m42 0h5" stroke="#302e2b" strokeWidth="4" strokeLinecap="round"/>
 <path d="M277 148l-5 23 8 2m-18 12q15 12 32-2" stroke="#91523e" strokeWidth="3" fill="none" strokeLinecap="round"/>
 <path d="M240 232l-23 19 12 27-12 13 49 66-19-104Zm64 0 24 19-12 27 13 13-61 68 30-106Z" fill="#f6fbf7" stroke="#bad5ca" strokeWidth="2"/>
 <path d="M226 247q-17 22-11 54 7 18 20 8 13-11 7-33l-8-26m78-7q27 16 23 48" stroke="#386d64" strokeWidth="5" fill="none" strokeLinecap="round"/>
 <circle cx="335" cy="294" r="9" fill="#608c80" stroke="#37685e" strokeWidth="3"/>
 <path d="M337 309h27l-3 23h-24Z" fill="#c2dcd1" stroke="#9dbeb0" strokeWidth="2"/>
 </g></svg>
}
export function Landing() {
 return <main className="landing"><section className="landing-hero">
 <div className="hero-copy"><div className="pill"><span className="live-dot"/> Consultations every day</div>
 <h1>Care that fits<br/>your <em>schedule.</em></h1>
 <p>Book a doctor’s consultation in a few simple steps. Choose your day, find an available time, and receive your confirmation instantly.</p>
 <div className="hero-actions"><Link className="button-link" to="/book">Book a consultation →</Link><a href="#how-it-works">How it works ↓</a></div></div>
 <div className="hero-visual"><CareIllustration/><div className="visual-caption"><span className="caption-icon">✚</span><div><strong>Carewell Clinic</strong><small>Daily consultations</small></div></div></div>
 </section>
 <section className="fact-strip" aria-label="Consultation details">
 { [['◷','5–9 PM','Daily consultation hours'],['▦','7 days','Open every week'],['◴','30 minutes','Per appointment']].map(([icon,title,desc])=><div key={title}><span className="fact-icon">{icon}</span><div><strong>{title}</strong><small>{desc}</small></div></div>)}
 </section>
 <section id="how-it-works" className="how"><div className="eyebrow">YOUR VISIT</div><h2>Three simple steps</h2>
 <div className="steps-grid">{[['01','Choose a date','Pick the day that works for you.'],['02','Select a time','See available consultation slots in real time.'],['03','Confirm your visit','Enter your details and save your booking reference.']].map(([n,title,desc])=><article key={n}><span>{n}</span><h3>{title}</h3><p>{desc}</p></article>)}</div>
 </section></main>
}
