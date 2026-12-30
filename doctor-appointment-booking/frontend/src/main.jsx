import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Routes, Route, Link, Navigate, useParams, useNavigate } from 'react-router-dom';
import { api, message } from './api';
import './style.css';
import './experience.css';
import { ClinicHome as Landing } from './ClinicHome';
import { Dashboard } from './Dashboard';
import { Login } from './Login';
import { AuthProvider, useAuth } from './auth';
function today() { const d = new Date(); return [d.getFullYear(), String(d.getMonth() + 1).padStart(2, '0'), String(d.getDate()).padStart(2, '0')].join('-') }
function time(t) { const [h, m] = t.split(':').map(Number); return (h % 12 || 12) + ':' + String(m).padStart(2, '0') + (h >= 12 ? ' PM' : ' AM') }
function Layout() {
    const { user, signOut } = useAuth();
    const [darkMode, setDarkMode] = useState(() => {
        const saved = window.localStorage.getItem('m-booking-theme');
        return saved ? saved === 'dark' : window.matchMedia?.('(prefers-color-scheme: dark)').matches;
    });

    useEffect(() => {
        document.documentElement.dataset.theme = darkMode ? 'dark' : 'light';
        window.localStorage.setItem('m-booking-theme', darkMode ? 'dark' : 'light');
    }, [darkMode]);

    if (!user) return <Routes><Route path="/login" element={<Login />} /><Route path="*" element={<Navigate to="/login" replace />} /></Routes>;
    return <><header className="site-header"><Link className="brand" to="/"><span className="brand-mark">✚</span> Dr. Vineeta Gupta</Link><nav aria-label="Main navigation"><Link to="/">Home</Link><Link to="/dashboard">Clinic dashboard</Link><button className="theme-toggle" type="button" onClick={() => setDarkMode(value => !value)} aria-label={darkMode ? 'Switch to light mode' : 'Switch to dark mode'} aria-pressed={darkMode}><span aria-hidden="true">{darkMode ? '☀' : '☾'}</span><span>{darkMode ? 'Light mode' : 'Dark mode'}</span></button><Link className="nav-cta" to="/book">Book a visit</Link><button className="sign-out" type="button" onClick={signOut}>Sign out</button></nav></header><Routes><Route path="/" element={<Landing />} /><Route path="/book" element={<Booking />} /><Route path="/dashboard" element={<Dashboard />} /><Route path="/confirmation/:id" element={<Confirmation />} /><Route path="/login" element={<Navigate to="/" replace />} /><Route path="*" element={<main>Page not found. <Link to="/">Return to home</Link></main>} /></Routes><footer>Happy Women Clinic · Daily consultations with Dr. Vineeta Gupta</footer></>
}
function Booking() {
    const [doctors, D] = useState([]), [doctor, S] = useState(''), [date, T] = useState(today()), [slots, U] = useState([]), [slot, V] = useState(''), [loading, L] = useState(false), [busy, B] = useState(false), [error, E] = useState(''), [refresh, R] = useState(0);
    const nav = useNavigate();
    useEffect(() => { api.get('/doctors').then(r => { D(r.data); if (r.data.length) S(String(r.data[0].id)) }).catch(e => E(message(e))) }, []);
    useEffect(() => {
        if (!doctor || !date) return; let active = true; L(true); U([]); V('');
        api.get('/doctors/' + doctor + '/slots', { params: { date } }).then(r => { if (active) U(r.data) }).catch(e => { if (active) E(message(e)) }).finally(() => { if (active) L(false) });
        return () => { active = false }
    }, [doctor, date, refresh]);
    async function submit(e) {
        e.preventDefault(); if (!slot) { E('Choose an available time.'); return } const f = new FormData(e.currentTarget); B(true); E('');
        try { const r = await api.post('/appointments', { doctorId: Number(doctor), date, startTime: slot, name: f.get('name'), mobile: f.get('mobile'), email: f.get('email'), age: Number(f.get('age')), gender: f.get('gender') || null, reason: f.get('reason') }); nav('/confirmation/' + r.data.bookingId) }
        catch (e) { E(message(e)); if (e.response?.status === 409) R(x => x + 1) } finally { B(false) }
    }
    return <main><section className="hero"><div className="eyebrow">CARE STARTS HERE</div><h1>Book a consultation with Vineeta Gupta</h1><p>Choose a convenient time for your visit. Consultations are available every day from 5 PM to 9 PM.</p></section>
        {error && <div role="alert" className="alert">{error}</div>}
        <div className="grid"><section className="card"><div className="step">01 · YOUR VISIT</div><h2>Select a date and time</h2>
            <label>Doctor<select value={doctor} onChange={e => S(e.target.value)}>{doctors.map(d => <option key={d.id} value={d.id}>{d.name} · {d.specialization}</option>)}</select></label>
            <label>Appointment date<input type="date" min={today()} value={date} onChange={e => T(e.target.value)} required /></label>
            <div className="legend"><span>● Available</span><span>● Unavailable</span></div>
            {loading ? <p role="status">Loading available times…</p> : <div className="slots">{slots.map(s => <button type="button" key={s.startTime} disabled={!s.available} aria-pressed={slot === s.startTime} className={slot === s.startTime ? 'selected' : ''} onClick={() => { V(s.startTime); E('') }}>{time(s.startTime)}<small>30 minutes</small></button>)}</div>}</section>
            <section className="card"><div className="step">02 · PATIENT DETAILS</div><h2>Complete your booking</h2><form onSubmit={submit}>
                <label>Full name<input name="name" maxLength="120" required autoComplete="name" /></label>
                <label>Mobile number<input name="mobile" type="tel" minLength="7" maxLength="25" required autoComplete="tel" /></label>
                <label>Email address<input name="email" type="email" maxLength="254" required autoComplete="email" /></label>
                <div className="pair"><label>Age<input name="age" type="number" min="0" max="120" required /></label><label>Gender (optional)<select name="gender"><option value="">Prefer not to say</option><option>Female</option><option>Male</option><option>Nonbinary</option><option>Other</option></select></label></div>
                <label>Reason for consultation<textarea name="reason" maxLength="1000" required rows="3" /></label>
                <button className="primary" disabled={busy || !slot}>{busy ? 'Booking…' : 'Confirm appointment'}</button></form></section></div></main>
}
function Confirmation() {
    const { id } = useParams(); const [data, D] = useState(null), [error, E] = useState(''), [busy, B] = useState(false);
    useEffect(() => { api.get('/appointments/' + encodeURIComponent(id)).then(r => D(r.data)).catch(e => E(message(e))) }, [id]);
    async function cancel() { if (!window.confirm('Cancel this appointment?')) return; B(true); try { const r = await api.post('/appointments/' + encodeURIComponent(id) + '/cancel'); D(r.data) } catch (e) { E(message(e)) } finally { B(false) } }
    return <main><section className="card confirmation"><div className="step">APPOINTMENT DETAILS</div><h1>{data?.status === 'CANCELLED' ? 'Appointment cancelled' : 'Booking confirmation'}</h1>{error && <div role="alert" className="alert">{error}</div>}
        {!data && !error && <p>Loading…</p>}{data && <><p>{data.doctorName}</p><p>{data.date} · {time(data.startTime)} – {time(data.endTime)}</p><p>Status: <strong>{data.status}</strong></p><p>Booking ID <code>{data.bookingId}</code></p>{data.status === 'BOOKED' && <button onClick={cancel} disabled={busy}>Cancel appointment</button>}</>}<p><Link to="/">Book another appointment</Link></p></section></main>
}
createRoot(document.getElementById('root')).render(<BrowserRouter><AuthProvider><Layout /></AuthProvider></BrowserRouter>);
