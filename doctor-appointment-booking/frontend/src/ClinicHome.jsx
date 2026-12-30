import React,{useEffect,useState} from 'react';
import {Link} from 'react-router-dom';
import {api,message} from './api';

function clock(value){const [h,m]=value.split(':').map(Number);return `${h%12||12}:${String(m).padStart(2,'0')} ${h>=12?'PM':'AM'}`}
export function ClinicHome(){
 const [doctors,setDoctors]=useState([]),[reviews,setReviews]=useState([]),[error,setError]=useState('');
 useEffect(()=>{Promise.all([api.get('/doctors'),api.get('/reviews')]).then(([d,r])=>{setDoctors(d.data);setReviews(r.data)}).catch(e=>setError(message(e)))},[]);
 return <main className="landing">
  <section className="landing-hero"><div className="hero-copy"><div className="pill"><span className="live-dot"/> Consultations every day</div><h1>Care that fits<br/>your <em>schedule.</em></h1><p>Meet a doctor who listens carefully, answers clearly, and helps you take the next step with confidence.</p><div className="hero-actions"><Link className="button-link" to="/book">Book a consultation →</Link><a href="#reviews">Read patient reviews ↓</a></div></div><div className="hero-visual"><div className="welcome-art" aria-hidden="true">✚</div><div className="visual-caption"><span className="caption-icon">✦</span><div><strong>Happy Women Clinic</strong><small>Thoughtful care, every day</small></div></div></div></section>
  <section className="doctor-section" aria-labelledby="doctors-heading"><div className="eyebrow">MEET YOUR CARE TEAM</div><h2 id="doctors-heading">Doctors who make time for you</h2>{error&&<div className="alert" role="alert">{error}</div>}<div className="doctor-grid">{doctors.map(doctor=><article className="doctor-card" key={doctor.id}><div className="doctor-avatar">{doctor.name.replace('Dr. ','').split(' ').map(part=>part[0]).join('').slice(0,2)}</div><div><h3>{doctor.name}</h3><p className="doctor-specialty">{doctor.specialization}</p><p className="muted">Daily appointments · {clock(doctor.availabilityStart)}–{clock(doctor.availabilityEnd)} · {doctor.slotDuration}-minute visits</p></div><Link className="text-link" to="/book">Choose this doctor →</Link></article>)}</div>{!doctors.length&&!error&&<p>Loading doctors…</p>}</section>
  <section id="reviews" className="reviews-section" aria-labelledby="reviews-heading"><div className="eyebrow">KIND WORDS</div><h2 id="reviews-heading">What patients say</h2><div className="review-grid">{reviews.map(review=><article className="review-card" key={review.id}><div className="stars" aria-label={`${review.rating} out of 5 stars`}>{'★'.repeat(review.rating)}<span>{'★'.repeat(5-review.rating)}</span></div><p>“{review.comment}”</p><strong>{review.patientName}</strong></article>)}</div></section>
 </main>
}
