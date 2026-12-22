'use strict';
const $=s=>document.querySelector(s), root=$('#root'), modal=$('dialog')
let state,me,apps,depts,pending,admin,finance,employee,period=12,timer
const page=location.pathname.slice(1)||'dashboard'
const esc=s=>String(s).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;').replaceAll("'","&#39;")
const money=n=>'₹'+n.toLocaleString('en-IN')
const sum=(items,key)=>items.reduce((x,a)=>x+a[key],0)
const date=s=>new Date(s+'T12:00:00').toLocaleDateString('en-GB',{day:'numeric',month:'short',year:'numeric'})
const days=s=>Math.round((Date.parse(s)-Date.parse(state.today))/86400000)
const find=id=>apps.find(a=>a.id==id)
const paths={
 dashboard:'M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z',
 subscriptions:'M2 7l10-5 10 5-10 5z M2 12l10 5 10-5 M2 17l10 5 10-5',
 optimization:'M12 2l2.6 7.4L22 12l-7.4 2.6L12 22l-2.6-7.4L2 12l7.4-2.6z M19 2v5m-2.5-2.5h5',
 renewals:'M4 5h16v16H4z M8 3v4m8-4v4M4 10h16 M8 14h2m4 0h2',
 budgets:'M20 8H4a2 2 0 0 1 0-4h13v4M2 6v13q0 2 2 2h16V8 M21 12h-6v5h6z',
 requests:'M5 4h14v17H5z M9 2h6v4H9z M9 14l2 2 5-5',
 people:'M15 21v-2a6 5 0 0 0-12 0v2 M13 7a4 4 0 1 1-8 0 4 4 0 1 1 8 0M17 4q6 3 0 7m0 4q5 1 4 6',
 activity:'M2 12h5l3-9 4 18 3-9h5',plus:'M12 4v16M4 12h16',close:'M5 5l14 14M19 5L5 19',
 logout:'M10 4H3v16h7M8 12h13m-5-5 5 5-5 5',export:'M12 3v12m-5-5 5 5 5-5M4 16v5h16v-5',menu:'M3 6h18M3 12h18M3 18h18',
 arrow:'M4 12h16m-6-6 6 6-6 6',search:'M17 10a7 7 0 1 1-14 0 7 7 0 1 1 14 0M15 15l6 6'}
const icon=k=>`<svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="${paths[k]}"/></svg>`
const brand='<div class="brand"><span class="mark"><i></i><i></i><i></i></span>LedgerGlass</div>'
const btn=(action,label,id='',cls='',ico='')=>`<button type="button" class="${cls}" data-action="${action}" data-key="${id}" aria-label="${label||action}">${ico?icon(ico):''}${label}</button>`
const close=btn('close','','','plain','close')
const link=(path,label)=>`<a class="btn plain" href="/${path}">${label} ${icon('arrow')}</a>`
function toast(msg){
 const out=$('output')
 out.textContent=msg
 clearTimeout(timer)
 timer=setTimeout(()=>out.textContent='',3500)
}
async function api(path,data={}){
 const headers={'Content-Type':'application/json'}
 const token=sessionStorage.getItem('ledgerToken')
 if(path!=='login'&&token)headers.Authorization='Bearer '+token
 const res=await fetch('/api/'+path,{method:'POST',headers,body:JSON.stringify(data)})
 const json=await res.json().catch(()=>({}))
 if(!res.ok){
  if(res.status===401&&path!=='login'){
   sessionStorage.removeItem('ledgerToken')
   location.replace('/login')
  }
  throw Error(json.error||'Request failed ('+res.status+')')
 }
 if(path==='login')sessionStorage.setItem('ledgerToken',json.token)
 if(path==='logout')sessionStorage.removeItem('ledgerToken')
 return json
}
function show(title,body){
 modal.innerHTML=`<div class="row"><h2>${title}</h2>${close}</div>${body}<div class="error" role="alert"></div>`
 if(!modal.open)modal.showModal()
 modal.scrollTop=0
}
const field=(name,label,value='',type='text',extra='')=>`<label>${label}<input required type="${type}" name="${name}" value="${esc(value)}" ${extra}></label>`
const select=(name,label,values,v)=>`<label>${label}<select name="${name}">${values.map(([id,n])=>`<option value="${id}" ${id==v?'selected':''}>${esc(n)}</option>`).join('')}</select></label>`
const hidden=(key,v)=>`<input type="hidden" name="${key}" value="${esc(v)}">`
const form=(path,body,submit,cls='stack')=>`<form data-path="${path}" class="${cls}">${body}<button class="white full">${submit}</button></form>`
function login(role='Admin'){
 document.title='Sign in · LedgerGlass'
 root.innerHTML=`<div class="login"><section>${brand}<h1>Software spend,<br>in focus.</h1><p>Track every subscription, manage access and find unused licences across your company.</p></section>
 <div class="panel stack"><div><h2>Welcome back</h2><p>Choose your role to sign in.</p></div>
 <div class="roles">${['Admin','Finance','Manager','Employee'].map(r=>btn('role',r,r,r===role?'chosen':'')).join('')}</div>
 ${form('login',hidden('role',role)+field('email','Work email',role.toLowerCase()+'@demo.in','email','autocomplete="username"')+field('password','Password','Glass@123','password','autocomplete="current-password"')+'<div class="error" role="alert"></div>','Sign in '+icon('arrow'))}
 <small>Local demo · Sample credentials are filled in for each role.</small></div></div>`
}
function product(a,detail=a.plan){
 const logos=new Map([
 ['Figma',`<svg viewBox="0 0 20 30"><rect width="12" height="10" rx="5" fill="#f24e1e"/><rect x="9" width="11" height="10" rx="5" fill="#ff7262"/><rect y="10" width="11" height="10" rx="5" fill="#a259ff"/><circle cx="15" cy="15" r="5" fill="#1abcfe"/><circle cx="5" cy="25" r="5" fill="#0acf83"/></svg>`],
 ['Slack',`<svg viewBox="0 0 24 24">${['#36c5f0','#2eb67d','#ecb22e','#e01e5a'].map((c,i)=>`<g transform="rotate(${90*i} 12 12)" fill="${c}"><rect x="1" y="6.5" width="10.5" height="5" rx="2.5"/><circle cx="9" cy="3.5" r="2.5"/></g>`).join('')}</svg>`],
 ['GitHub','<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="12"/><path fill="white" d="M5 10L5 5L9 7Q12 6 15 7L19 5V10Q21 16 14 17L15 24H9L10 17Q3 16 5 10"/></svg>'],
 ['Notion','<b style="border:2px solid;padding:0 3px;font: bold 19px Georgia">N</b>'],['Vercel','▲'],['Linear','◒']])
 return `<div class="product"><span class="logo">${logos.get(a.name)||esc(a.name[0])}</span><div>${esc(a.name)}<small>${esc(detail||'')}</small></div></div>`
}
const table=(heads,rows)=>rows.length?`<div class="scroll"><table><thead><tr>${heads.map(h=>`<th>${h}</th>`).join('')}</tr></thead><tbody>${rows.join('')}</tbody></table></div>`:'<div class="empty">No matching records</div>'
const tr=(cols,id)=>`<tr ${id?`data-id="${id}" tabindex="0"`:''}>${cols.map(c=>`<td>${c}</td>`).join('')}</tr>`
const due=a=>`<span class="badge ${a.days<=7?'warn':''}">${a.days<0?'Overdue':!a.days?'Today':'In '+a.days+' days'}</span>`
const metric=(name,value,note,ico)=>`<div class="panel"><div class="label">${icon(ico)}${name}</div><strong>${value}</strong><small>${note}</small></div>`
const bar=(x)=>`<div class="bar"><i style="width:${Math.min(100,x)}%;color:${x>100?'#ffb88c':'#e6e8ec'}"></i></div>`
function chart(){
 const series=[...state.history].reverse().concat({month:state.today,amount:sum(apps,'cost')}).slice(-period)
 const max=Math.max(...series.map(s=>s.amount),1), min=Math.min(...series.map(s=>s.amount))
 const unit=max>10000?5000:100
 const step=Math.ceil(Math.max(max-min,max*.25)/3/unit)*unit
 const high=Math.ceil(max/unit)*unit+Math.floor(step*.25/unit)*unit
 const pts=series.map((s,i)=>[i*100/Math.max(1,series.length-1),(high-s.amount)*25/step])
 let path='M'+pts[0]
 pts.slice(1).forEach(([x,y],i)=>{const [px,py]=pts[i], mid=(px+x)/2;path+=` C${mid},${py} ${mid},${y} ${x},${y}`})
 return `<div class="chart"><div class="plot">${[0,1,2,3,4].map(i=>`<div class="tick" style="top:${i*25}%"><span>${unit===5000?'₹'+Number(((high-i*step)/1000).toFixed(2))+'k':money(high-i*step)}</span></div>`).join('')}
 <svg viewBox="0 0 100 100" preserveAspectRatio="none"><defs><linearGradient id="fade" x2="0" y2="1"><stop stop-color="#ffffff" stop-opacity=".29"/><stop offset="1" stop-color="#fff" stop-opacity=".01"/></linearGradient></defs><path d="${path} L100 100H0Z" fill="url(#fade)"/><path d="${path}" stroke="white" stroke-width="2.4" vector-effect="non-scaling-stroke" fill="none"/></svg>
 ${pts.map(([x,y],i)=>`<span class="month" style="left:${x}%">${date(series[i].month).split(' ')[1]}</span><button class="point" style="left:${x}%;top:${y}%" aria-label="${date(series[i].month).slice(3)} · ${money(series[i].amount)}"></button>`).join('')}</div></div>`
}
function dashboard(){
 if(employee)return employeeHome()
 const cost=sum(apps,'cost'),budget=sum(depts,'budget'),capacity=sum(apps,'seats'),filled=state.seats.length
 const colors=['#fafafa','#bbc1ce','#8c939f','#606671','#41444c']
 let angle=0
 const segments=depts.map((d,i)=>{const start=angle;angle+=d.cost*360/(cost||1);return `${colors[i]} ${start}deg ${Math.max(start,angle-1.5)}deg,transparent 0 ${angle}deg`})
 const prev=state.history[0]?.amount
 return `<div class="metrics">
 ${metric('Monthly spend',money(cost),prev?`${cost>=prev?'↗':'↘'} ${Math.abs((cost/prev-1)*100).toFixed(1)}% vs last month`:'Current run rate','budgets')}
 ${metric('Subscriptions',apps.length,apps.filter(a=>a.days<=30).length+' due in 30 days or overdue','subscriptions')}
 ${metric('Seat utilization',Math.round(100*filled/(capacity||1))+'%',filled+' of '+capacity+' seats assigned','people')}
 <a href="/optimization">${metric('Potential savings',money(sum(apps,'saving')),'<span class="good">Review monthly savings →</span>','optimization')}</a></div>
 <div class="split"><section class="panel"><div class="row"><h2>Spend overview</h2><select id="period" aria-label="Chart period">${[12,6,3].map(n=>`<option value="${n}" ${period===n?'selected':''}>Last ${n} months</option>`).join('')}</select></div>
 <div class="label"><span>Monthly equivalent · INR</span></div><div id="chart">${chart()}</div></section>
 <section class="panel"><h2>Spend by department</h2><div class="ring" style="background:${cost?'conic-gradient('+segments.join(',')+')':'#555'}"><div>${Math.round(100*cost/budget)}%<small>of budget</small></div></div>
 ${depts.map((d,i)=>`<div class="row legend"><span><i class="dot" style="background:${colors[i]}"></i>${esc(d.name)}</span>${money(d.cost)}</div>`).join('')}</section></div>
 <section class="panel"><div class="row"><h2>Upcoming renewals</h2>${link('renewals','View all')}</div>${renewals(apps.slice(0,5))}</section>`
}
function renewals(list){
 return table(['Software','Department','Billing','Renewal date','Amount due','Status'],list.map(a=>tr([product(a),a.department,a.cycle,date(a.renewal),money(a.cost*(a.cycle==='Annual'?12:1)),due(a)],a.id)))
}
function employeeHome(){
 return `<section class="stack"><h2>My software</h2><div class="grid">${apps.filter(a=>a.users.length).map(a=>`<div class="panel stack">${product(a)}<p>Last activity · ${date(a.users[0].used)}</p>${btn('used','Record use today',a.id)}</div>`).join('')||'No assigned seats yet.'}</div><h2>Request software</h2><div class="grid">${apps.filter(a=>!a.users.length).map(a=>`<div class="panel row">${product(a)}${pending.some(r=>r.app===a.id)?'<span class="badge">Pending</span>':btn('request','Request',a.id)}</div>`).join('')}</div></section>`
}
function inventory(){
 let list=apps.filter(a=>(a.name+' '+a.plan+' '+a.department).toLowerCase().includes($('#query').value.toLowerCase())&&(!$('#filter').value||a.cycle===$('#filter').value))
 const sort=$('#sort').value
 if(sort==='name')list.sort((a,b)=>a.name.localeCompare(b.name))
 if(sort==='cost')list.sort((a,b)=>b.cost-a.cost)
 $('#results').innerHTML=page==='renewals'?renewals(list):table(['Software','Department','Assigned','Monthly cost','Billing','Renewal'],list.map(a=>tr([product(a),a.department,a.users.length+' / '+a.seats+bar(a.users.length*100/a.seats),money(a.cost),a.cycle,date(a.renewal)],a.id)))
}
function catalog(){
 return `<section class="panel stack"><div class="row"><input type="search" placeholder="Search software or team" aria-label="Search" id="query"><div class="flex"><select id="filter" aria-label="Billing"><option value="">All billing</option><option>Annual</option><option>Monthly</option></select><select id="sort" aria-label="Sort by"><option value="">Next renewal</option><option value="cost">Highest cost</option><option value="name">Name A–Z</option></select></div></div><div id="results"></div></section>`
}
function optimize(){
 const total=sum(apps,'saving')
 return `<div class="stack"><div class="panel"><div class="label">Potential annual savings</div><strong class="big good">${money(total*12)}</strong><p>${money(total)} per month by removing unassigned seats, keeping at least one per contract. Review inactive users separately.</p></div>
 <div class="grid">${apps.filter(a=>a.saving||a.idle).sort((a,b)=>b.saving-a.saving).map(a=>`<div class="panel stack">${product(a)}<div class="row"><p>Unassigned seats</p>${a.seats-a.users.length}</div><div class="row"><p>Inactive for 30+ days</p>${a.idle}</div><div class="row line"><strong class="good">${money(a.saving)}/mo</strong>${btn('details','Review',a.id)}</div></div>`).join('')||'No unused or inactive seats.'}</div></div>`
}
function budgets(){
 return `<div class="grid">${depts.map(d=>`<section class="panel stack"><div class="row"><h2>${d.name}</h2>${finance?btn('budget','Edit budget',d.id):''}</div><div><strong class="big">${money(d.cost)}</strong><p>of ${money(d.budget)} per month</p>${bar(d.cost/d.budget*100)}<span class="${d.cost>d.budget?'warn':'good'}">${money(Math.abs(d.budget-d.cost))} ${d.cost>d.budget?'over budget':'remaining'}</span></div>${apps.filter(a=>a.dept===d.id).map(a=>`<div class="row line">${product(a)}${money(a.cost)}</div>`).join('')}</section>`).join('')}</div>`
}
function requests(){
 return `<section class="stack">${[...pending,...state.requests.filter(r=>r.status!=='Pending')].map(r=>`<div class="panel stack"><div class="row">${product({name:r.software},r.requester+' · '+date(r.created))}<span class="badge ${r.status==='Approved'?'good':r.status==='Pending'?'warn':''}">${r.status}</span></div><p style="overflow-wrap:anywhere">${esc(r.reason)}</p>${r.reviewerName?'Reviewed by '+esc(r.reviewerName):employee?'':`<div class="row line"><small>${find(r.app).seats-find(r.app).users.length} seats available</small>${admin||me.role==='Manager'?`<div class="flex">${btn('Declined','Decline',r.id)}${btn('Approved','Approve',r.id,'white')}</div>`:''}</div>`}</div>`).join('')||'<p>No requests yet.</p>'}</section>`
}
function people(){
 return '<section class="panel">'+table(['Team member','Department','Role','Seats'],state.people.map(u=>tr([product(u,u.email),depts.find(d=>d.id===u.dept).name,u.role,state.seats.filter(l=>l.person===u.id).length],u.id)))+'</section>'
}
function activity(){
 return '<section class="panel stack">'+(state.audit.map(e=>`<div class="row line"><div>${esc(e.event)}<small>${esc(e.name)}</small></div><small>${e.stamp}</small></div>`).join('')||'No activity')+'</section>'
}
const pages={
 dashboard:['Dashboard','Overview','Monitor software spending and licence usage.',dashboard],
 subscriptions:['Subscriptions','Subscriptions','Open a contract to manage seats and billing.',catalog],
 optimization:['Optimization','Optimization','Find unused seats and review inactive assignments.',optimize],
 renewals:['Renewals','Renewals','Open a contract to record its next billing cycle.',catalog],
 budgets:['Budgets','Budgets','Track monthly limits by department.',budgets],
 requests:['Requests','Access requests','Track software access decisions.',requests],
 people:['People','People','Select a team member to view their software.',people],
 activity:['Activity log','Activity log','Latest 200 changes recorded in local time.',activity]
}
async function render(){
 if(page==='login')return login()
 state=await api('state')
 me=state.user
 admin=me.role==='Admin'
 finance=admin||me.role==='Finance'
 employee=me.role==='Employee'
 pending=state.requests.filter(r=>r.status==='Pending')
 apps=state.apps.map(a=>{
  const users=state.seats.filter(l=>l.app===a.id)
  return {...a,users,department:state.departments.find(d=>d.id===a.dept).name,days:days(a.renewal),cost:a.price*a.seats,saving:(a.seats-Math.max(users.length,1))*a.price,idle:users.filter(l=>days(l.used)<=-30).length}
 })
 depts=state.departments.map(d=>({...d,cost:sum(apps.filter(a=>a.dept===d.id),'cost')})).sort((a,b)=>b.cost-a.cost)
 const allowed=employee?['dashboard','requests']:Object.keys(pages).filter(k=>(k!=='people'||admin)&&(k!=='activity'||finance))
 if(!allowed.includes(page))return location.replace('/dashboard')
 const [label,title,sub,content]=pages[page]
 const home=employee&&page==='dashboard'
 document.title=(home?'My software':title)+' · LedgerGlass'
 root.innerHTML=`<aside><div class="row">${brand}${btn('menu','','','plain mobile','close')}</div><nav><small>Workspace</small>${allowed.map(k=>`${k==='requests'?'<small>Organization</small>':''}<a href="/${k}" class="${page===k?'active':''}">${icon(k)}${k==='dashboard'&&employee?'My software':pages[k][0]}${k==='requests'&&pending.length?`<b>${pending.length}</b>`:''}</a>`).join('')}</nav>
 <div class="flex profile"><span class="avatar">${me.name.split(' ').map(x=>x[0]).join('')}</span><div>${esc(me.name)}<small>${me.role}</small></div>${btn('logout','','','plain','logout')}</div></aside>
 <main><header class="row"><div class="flex">${btn('menu','','','plain mobile','menu')}<span class="hide">Acme Studio　/</span> ${home?'My software':label}</div><div class="flex">${!employee?btn('search','','','plain','search'):''}<span>${date(state.today)}</span></div></header>
 <div class="row title"><div><h1>${home?'Hello, '+esc(me.name.split(' ')[0]):title}</h1><p>${home?'Manage your licences and request access.':sub}</p></div>
 <div class="flex">${!employee&&['dashboard','subscriptions','budgets','renewals','optimization'].includes(page)?btn('export','Export','','','export'):''}${admin&&['dashboard','subscriptions'].includes(page)?btn('new','Add subscription','','white','plus'):''}</div></div>
 ${content()}</main>`
 if($('#results')){
  inventory()
  for(const id of ['query','filter','sort'])$('#'+id).oninput=inventory
 }
 if($('#period'))$('#period').onchange=e=>{period=+e.target.value;$('#chart').innerHTML=chart()}
}
function details(a){
 show('Contract details',`<div class="stack">${product(a,a.plan+' · '+a.department)}
 <div class="row line"><p>Monthly spend</p>${a.seats} × ${money(a.price)} = ${money(a.cost)}</div>
 <div class="row"><p>${a.cycle} renewal</p>${date(a.renewal)}</div>
 <div class="flex">${admin?btn('edit','Edit',a.id):''}${finance?btn('renew','Record renewal',a.id):''}${admin?btn('archive','Archive',a.id,'danger'):''}</div>
 ${a.saving?`<div class="panel stack"><h3 class="good">Save ${money(a.saving)} per month</h3><p>Reduce the contract from ${a.seats} to ${Math.max(1,a.users.length)} seats.</p>${admin?btn('trim','Reduce paid seats',a.id,'white'):''}</div>`:''}
 <h3>Assignments · ${a.users.length} / ${a.seats}</h3>
 ${a.users.map(l=>`<div class="row line"><div>${esc(l.name)}<small class="${days(l.used)<=-30?'warn':''}">Last activity ${date(l.used)}</small></div>${admin?btn('release','Release',a.id+'-'+l.person):''}</div>`).join('')}</div>`)
}
function edit(a={}){
 show(a.id?'Edit subscription':'Add subscription',form('save',hidden('id',a.id||'')+field('name','Software name',a.name,'text','maxlength="60"')+field('plan','Plan',a.plan,'text','maxlength="60"')+select('dept','Owning department',depts.map(d=>[d.id,d.name]),a.dept)+select('cycle','Billing cycle',[['Monthly','Monthly'],['Annual','Annual']],a.cycle)+field('price','₹ per seat per month',a.price,'number','min="1" max="10000000"')+field('seats','Paid seats',a.seats||1,'number','min="1" max="10000"')+field('renewal','Next renewal',a.renewal||state.today,'date',`min="${state.today}"`)+'<small>For annual plans enter the monthly equivalent per seat, rounded to whole rupees.</small>','Save subscription','form'))
}
function download(){
 const rows=page==='budgets'?[['Department','Monthly INR','Budget INR'],...depts.map(d=>[d.name,d.cost,d.budget])]:[['Software','Plan','Department','Seats','Assigned','Monthly INR','Potential monthly savings INR','Cycle','Renewal'],...apps.map(a=>[a.name,a.plan,a.department,a.seats,a.users.length,a.cost,a.saving,a.cycle,a.renewal])]
 const csv=rows.map(row=>row.map(v=>'"'+String(v).replace(/^[\s]*[=+@-]/,"'$&").replaceAll('"','""')+'"').join(',')).join('\r\n')
 const a=document.createElement('a')
 a.href=URL.createObjectURL(new Blob(['\ufeff'+csv],{type:'text/csv'}))
 a.download='LedgerGlass-'+page+'-'+state.today+'.csv'
 a.click()
 setTimeout(()=>URL.revokeObjectURL(a.href),1000)
}
function confirmAction(path,params,msg,label){
 show(label,form(path,Object.entries(params).map(([k,v])=>hidden(k,v)).join('')+`<p>${esc(msg)}</p><small>This updates local records only.</small>`,label))
}
function action(key,id){
 // Role selection runs before the authenticated catalogue is available.
 if(key==='role'){
  login(id)
  $('.roles .chosen').focus()
  return
 }
 const [appId,person]=id.split('-'),a=find(appId)
 switch(key){
 case 'close':return modal.close()
 case 'menu':return $('aside').classList.toggle('open')
 case 'logout':return api('logout').then(()=>location.replace('/login')).catch(e=>toast(e.message))
 case 'export':return download()
 case 'search':
  show('Find software','<input id="lookup" class="full" placeholder="Search subscriptions" aria-label="Search subscriptions"><div class="stack" id="matches"></div>')
  $('#lookup').oninput=()=>$('#matches').innerHTML=apps.filter(x=>x.name.toLowerCase().includes($('#lookup').value.toLowerCase())).map(x=>`<button class="plain full" data-action="details" data-key="${x.id}" style="justify-content:flex-start">${product(x)}</button>`).join('')||'<p>No matches</p>'
  $('#lookup').oninput()
  return
 case 'new':return edit()
 case 'edit':return edit(a)
 case 'details':return details(a)
 case 'budget':{
  const d=depts.find(d=>d.id==id)
  return show(d.name,form('budget',hidden('id',id)+field('budget','Monthly budget (₹)',d.budget,'number','min="1"'),'Save budget'))
 }
 case 'used':return confirmAction('used',{id},'Record activity on '+a.name+' for today?','Record use')
 case 'renew':return confirmAction('renew',{id,renewal:a.renewal},'Move '+a.name+' forward one billing cycle from '+date(a.renewal)+'?','Record renewal')
 case 'archive':return confirmAction('archive',{id},'Archive '+a.name+' and release all assignments? This cannot be undone from the dashboard.','Archive contract')
 case 'trim':return confirmAction('trim',{id,target:Math.max(1,a.users.length),before:a.seats,price:a.price},'Remove unused seats for '+a.name+' and lower projected spend by '+money(a.saving)+' per month?','Reduce paid seats')
 case 'release':return confirmAction('release',{id:appId,person},'Release '+a.name+' for '+a.users.find(l=>l.person==person).name+'? Paid capacity stays unchanged.','Release seat')
 case 'request':return show('Request '+esc(a.name),form('request',hidden('id',id)+'<label>Why do you need access?<textarea name="reason" rows="4" required maxlength="300"></textarea></label>','Submit request'))
 case 'Approved':case 'Declined':{
  const r=pending.find(r=>r.id==id)
  return confirmAction('review',{id,status:key},r.requester+' · '+r.software,key==='Approved'?'Approve request':'Decline request')
 }
 }
}
document.addEventListener('click',e=>{
 const button=e.target.closest('[data-action]'),row=e.target.closest('[data-id]')
 if(button)return action(button.dataset.action,button.dataset.key)
 if(row){
  const id=row.dataset.id
  if(page!=='people')return details(find(id))
  const u=state.people.find(p=>p.id==id)
  show(esc(u.name),'<div class="stack">'+(apps.filter(a=>a.users.some(l=>l.person==id)).map(a=>product(a)).join('')||'No software assigned')+'</div>')
 }
 if($('aside.open')&&!e.target.closest('aside'))$('aside').classList.remove('open')
})
document.addEventListener('keydown',e=>{if(e.key==='Enter'&&e.target.matches('tr[data-id]'))e.target.click()})
document.addEventListener('submit',async e=>{
 e.preventDefault()
 const f=e.target,path=f.dataset.path,button=f.querySelector('button')
 button.disabled=true
 try{
  await api(path,Object.fromEntries(new FormData(f)))
  if(path==='login')return location.replace('/dashboard')
  modal.close()
  await render()
  toast('Changes saved')
 }catch(err){
  $('.error').textContent=err.message
  button.disabled=false
 }
})
render().catch(e=>toast(e.message))

