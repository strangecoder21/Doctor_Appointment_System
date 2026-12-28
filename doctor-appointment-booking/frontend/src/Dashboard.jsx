import React, {useEffect,useState} from 'react';
import {Link} from 'react-router-dom';
import {api,message} from './api';
function localDate() {
 const d=new Date(); return [d.getFullYear(),String(d.getMonth()+1).padStart(2,'0'),String(d.getDate()).padStart(2,'0')].join('-');
}
function label(date,options) { return new Date(date+'T12:00:00').toLocaleDateString(undefined,options) }
function clock(t) { const [h,m]=t.split(':').map(Number); return (h%12||12)+':'+String(m).padStart(2,'0')+(h>=12?' PM':' AM') }
export function Dashboard() {
 const [date,D]=useState(localDate),[overview,O]=useState(null),[doctors,T]=useState([]),[doctor,S]=useState(''),
  [slots,U]=useState([]),[error,E]=useState(''),[updated,V]=useState(''),[refresh,R]=useState(0),[loading,L]=useState(true);
 useEffect(()=>{api.get('/doctors').then(r=>{T(r.data);if(r.data.length)S(String(r.data[0].id))}).catch(e=>E(message(e)))},[]);
 useEffect(()=>{
  let active=true; const controller=new AbortController();
  async function load(){
   try {
    const [a,b]=await Promise.all([
     api.get('/overview',{params:{date},signal:controller.signal}),
     doctor?api.get('/doctors/'+doctor+'/slots',{params:{date},signal:controller.signal}):Promise.resolve({data:[]})
    ]);
    if(active){O(a.data);U(b.data);E('');V(new Date().toLocaleTimeString())}
   } catch(e){if(active)E(message(e))}
   finally{if(active)L(false)}
  }
  L(true); O(null); U([]); load();
  const timer=setInterval(load,30000);
  return ()=>{active=false;controller.abort();clearInterval(timer)};
 },[date,doctor,refresh]);
 const day=overview?.week.find(d=>d.date===date);
 const total=d=>d.booked+d.completed+d.cancelled;
 const max=Math.max(1,...(overview?.week||[]).map(total));
 return <main className="dashboard">
 <div className="dash-heading"><div><div className="eyebrow">CLINIC OPERATIONS</div><h1>Clinic dashboard</h1>
 <p>Follow consultation activity and the daily slot schedule.</p></div>
 <button onClick={()=>R(x=>x+1)}>↻ Refresh</button></div>
 <div className="dash-toolbar"><label>Schedule date<input type="date" value={date} onChange={e=>{if(e.target.value)D(e.target.value)}}/></label>
 <label>Doctor<select value={doctor} onChange={e=>S(e.target.value)}>{doctors.map(d=><option key={d.id} value={d.id}>{d.name}</option>)}</select></label>
 <small aria-live="polite">{loading?'Loading…':updated?'Updated '+updated:'Awaiting update'} · Auto-refresh 30s</small></div>
 {error&&<div className="alert" role="alert">{error}</div>}
 {day&&<>
 <div className="metrics">{[['Booked',day.booked,'booked'],['Completed',day.completed,'completed'],['Cancelled',day.cancelled,'cancelled']].map(([title,n,cls])=>
 <article className={'metric '+cls} key={title}><span>{title}</span><strong>{n}</strong><small>Selected day</small></article>)}</div>
 <div className="dash-grid"><section className="card"><div className="step">WEEKLY ACTIVITY</div><h2>Appointments by day</h2>
 <div className="week-list">{overview.week.map(d=><button key={d.date} className={'week-row '+(d.date===date?'active':'')} onClick={()=>D(d.date)}>
 <span>{label(d.date,{weekday:'short'})}</span><span className="bar-track"><span style={{width:(total(d)/max*100)+'%'}}/></span><strong>{total(d)}</strong></button>)}</div>
 <p className="muted">Includes booked, completed and cancelled appointments across all doctors.</p></section>
 <section className="card"><div className="step">DAILY SCHEDULE</div><h2>{label(date,{weekday:'long',month:'short',day:'numeric'})}</h2>
 <div className="schedule-list">{slots.map(s=><div key={s.startTime}><span>{clock(s.startTime)} – {clock(s.endTime)}</span><b className={s.available?'tag available':'tag unavailable'}>{s.available?'Available':'Unavailable'}</b></div>)}</div>
 {!slots.length&&<p>No slots to display.</p>}</section></div>
 <section className="card delivery"><div className="step">WHATSAPP OUTBOX</div><h2>Notification activity</h2>
 <p className="muted">WhatsApp notifications are {overview.whatsappEnabled?'enabled':'disabled'}.</p>
 <div className="delivery-counts"><span>Pending <b>{overview.pendingNotifications}</b></span><span>Accepted <b>{overview.acceptedNotifications}</b></span><span>Failed <b>{overview.failedNotifications}</b></span></div>
 <p className="muted">All-time counts. Accepted means the provider accepted the request, not confirmed delivery.</p></section>
 </>}
 <p className="muted">This view contains aggregate activity only. <Link to="/book">Open booking</Link></p>
 </main>
}
