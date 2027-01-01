import { useEffect, useMemo, useState } from 'react'
import { Search, ShoppingBag, Menu, X, Plus, Minus, Trash2, ArrowRight, CheckCircle2, PackageCheck, Truck, ShieldCheck } from 'lucide-react'
import { categories } from './data/products'
import { fetchProducts } from './api/products'

const money = n => new Intl.NumberFormat('en-ZA', { style: 'currency', currency: 'ZAR', maximumFractionDigits: 0 }).format(n)
const read = (key, fallback) => { try { return JSON.parse(localStorage.getItem(key)) ?? fallback } catch { return fallback } }

export default function App() {
 const [products,setProducts]=useState([]),[cart,setCart]=useState(()=>read('ha-cart',[]))
 const [loading,setLoading]=useState(true),[loadError,setLoadError]=useState(''),[checkoutError,setCheckoutError]=useState(''),[submitting,setSubmitting]=useState(false)
 const [category,setCategory]=useState('All products'),[query,setQuery]=useState(''),[cartOpen,setCartOpen]=useState(false),[checkoutOpen,setCheckoutOpen]=useState(false),[confirmation,setConfirmation]=useState(null),[mobileMenu,setMobileMenu]=useState(false)
 const [form,setForm]=useState({name:'',email:'',phone:'',address:'',payment:'Cash on delivery (simulation)'})
 useEffect(()=>{let active=true;fetchProducts().then(data=>{if(active){setProducts(data);setLoadError('')}}).catch(error=>{if(active)setLoadError(error.message)}).finally(()=>{if(active)setLoading(false)});return()=>{active=false}},[]);useEffect(()=>localStorage.setItem('ha-cart',JSON.stringify(cart)),[cart])
 const visible=useMemo(()=>products.filter(p=>(category==='All products'||p.category===category)&&`${p.name} ${p.brand} ${p.category}`.toLowerCase().includes(query.toLowerCase())),[products,category,query])
 const count=cart.reduce((n,i)=>n+i.quantity,0),subtotal=cart.reduce((n,i)=>{const p=products.find(x=>x.id===i.productId);return n+(p?p.price*i.quantity:0)},0)
 function add(id){const p=products.find(x=>x.id===id);if(!p||p.stock<1)return;setCart(old=>{const f=old.find(x=>x.productId===id);return f?old.map(x=>x.productId===id?{...x,quantity:Math.min(x.quantity+1,p.stock)}:x):[...old,{productId:id,quantity:1}]});setCartOpen(true)}
 function changeQty(id,d){const p=products.find(x=>x.id===id);setCart(old=>old.map(x=>x.productId===id?{...x,quantity:Math.max(0,Math.min(p?.stock??0,x.quantity+d))}:x).filter(x=>x.quantity>0))}
 async function placeOrder(e){
  e.preventDefault();
  setCheckoutError('');
  setSubmitting(true);
  try {
   const response=await fetch(`${(import.meta.env.VITE_API_BASE_URL||'http://localhost:8080').replace(/[/]$/,'')}/api/orders`,{
    method:'POST',
    headers:{'Content-Type':'application/json',Accept:'application/json'},
    body:JSON.stringify({
     customerName:form.name,
     customerEmail:form.email,
     customerPhone:form.phone,
     deliveryAddress:form.address,
     paymentMethod:form.payment,
     items:cart.map(item=>({productId:item.productId,quantity:item.quantity}))
    })
   });
   const data=await response.json().catch(()=>({}));
   if(!response.ok) throw new Error(data.message||`Checkout failed (HTTP ${response.status}).`);
   const order={
    number:data.orderReference,
    customer:form,
    items:data.items.map(item=>({productId:item.productId,quantity:item.quantity,product:{name:item.productName,price:Number(item.unitPrice)}})),
    total:Number(data.total)
   };
   try { setProducts(await fetchProducts()); } catch {}
   setCart([]);
   setCheckoutOpen(false);
   setConfirmation(order);
   setForm({name:'',email:'',phone:'',address:'',payment:'Cash on delivery (simulation)'});
  } catch(error) {
   setCheckoutError(error.message||'Unable to place order. Try again.');
   try { setProducts(await fetchProducts()); } catch {}
  } finally {
   setSubmitting(false);
  }
 }
 return <div className="app-shell">
 <div className="topline">A better home starts here <span>•</span> Shop appliances with confidence</div>
 <header className="header"><a className="brand" href="#"><span className="brand-mark">HA</span><span className="brand-name">HOME &<br/>APPLIANCES</span></a>
 <nav className={mobileMenu?'nav nav-open':'nav'}><a href="#shop" onClick={()=>setMobileMenu(false)}>Shop</a><a href="#categories" onClick={()=>setMobileMenu(false)}>Categories</a><a href="#why-ha" onClick={()=>setMobileMenu(false)}>Why HA</a></nav>
 <div className="header-actions"><label className="search-box"><Search size={17}/><input value={query} onChange={e=>setQuery(e.target.value)} placeholder="Search products"/></label><button className="cart-button" onClick={()=>setCartOpen(true)}><ShoppingBag size={19}/><span>Cart</span><b>{count}</b></button><button className="mobile-toggle" onClick={()=>setMobileMenu(!mobileMenu)}>{mobileMenu?<X/>:<Menu/>}</button></div></header>
 <main><section className="hero"><div className="hero-copy"><div className="eyebrow"><span/> HOME ESSENTIALS, MADE SIMPLE</div><h1>Make your house<br/><em>feel like home.</em></h1><p>Thoughtful appliances for everyday living. Find the essentials that make home work better.</p><a className="primary-button" href="#shop">Explore the collection <ArrowRight size={17}/></a><div className="hero-proof"><span><ShieldCheck size={16}/> Carefully selected</span><span><PackageCheck size={16}/> Stock shown</span></div></div><div className="hero-visual"><div className="hero-image"/><div className="hero-note"><Truck/><span><b>Home starts here</b><small>Everyday essentials in one place</small></span></div><div className="hero-stamp">HA<small>HOME EDIT</small></div></div></section>
 <section className="category-strip" id="categories"><div><span className="section-kicker">FIND WHAT YOU NEED</span><h2>Shop by category</h2></div><div className="category-pills">{categories.slice(1).map(c=><button key={c} onClick={()=>{setCategory(c);document.getElementById('shop').scrollIntoView({behavior:'smooth'})}}>{c}<ArrowRight size={14}/></button>)}</div></section>
 <section className="shop-section" id="shop"><div className="shop-heading"><div><span className="section-kicker">THE HA COLLECTION</span><h2>Everyday essentials.</h2><p>Useful appliances, selected for your home.</p></div><span>Showing {visible.length} products</span></div><div className="filter-row">{categories.map(c=><button key={c} className={category===c?'filter active':'filter'} onClick={()=>setCategory(c)}>{c}</button>)}</div>
 {loading?<div className="empty-state">Loading products from the HA catalogue…</div>:loadError?<div className="empty-state"><b>Catalogue unavailable.</b><p>{loadError}</p></div>:visible.length?<div className="product-grid">{visible.map(p=><article className="product-card" key={p.id}><div className="product-image-wrap"><img src={p.image} alt={p.name} onError={e=>{e.currentTarget.src='https://placehold.co/700x550/F1F2F3/172B43?text=HA+Product'}}/>{p.badge&&<span className="product-badge">{p.badge}</span>}<span className={p.stock?'stock-tag':'stock-tag out'}>{p.stock? p.stock+' available':'Out of stock'}</span></div><div className="product-info"><div className="product-brand">{p.brand}<span>{p.category}</span></div><h3>{p.name}</h3><div className="product-bottom"><strong>{money(p.price)}</strong><button disabled={!p.stock} onClick={()=>add(p.id)} aria-label={'Add '+p.name}><Plus size={17}/></button></div></div></article>)}</div>:<div className="empty-state">No products match your search.</div>}</section>
 <section className="why-section" id="why-ha"><div><span className="section-kicker">THE HA DIFFERENCE</span><h2>Shopping for home,<br/>without the hassle.</h2></div><div className="why-grid"><div><ShieldCheck/><b>Clear product details</b><p>Know what you are buying before it reaches your cart.</p></div><div><PackageCheck/><b>Visible availability</b><p>See available quantities and avoid unavailable stock.</p></div><div><Truck/><b>Simple order process</b><p>A straightforward checkout from start to finish.</p></div></div></section></main>
 <footer><a className="brand footer-brand" href="#"><span className="brand-mark">HA</span><span className="brand-name">HOME &<br/>APPLIANCES</span></a><span>© 2027 HA Home & Appliances. Demonstration store.</span><span>Prices in South African rand (ZAR)</span><a href="/admin">Admin</a></footer>
 {cartOpen&&<div className="overlay" onMouseDown={e=>e.target===e.currentTarget&&setCartOpen(false)}><aside className="drawer"><div className="drawer-head"><h2>Shopping cart ({count})</h2><button className="icon-button" onClick={()=>setCartOpen(false)}><X/></button></div>{cart.length?<><div className="cart-lines">{cart.map(i=>{const p=products.find(x=>x.id===i.productId);if(!p)return null;return <div className="cart-line" key={p.id}><img src={p.image} alt=""/><div className="cart-line-info"><b>{p.name}</b><strong>{money(p.price)}</strong><div className="qty"><button onClick={()=>changeQty(p.id,-1)}><Minus size={13}/></button><span>{i.quantity}</span><button disabled={i.quantity>=p.stock} onClick={()=>changeQty(p.id,1)}><Plus size={13}/></button><button className="remove" onClick={()=>setCart(old=>old.filter(x=>x.productId!==p.id))}><Trash2 size={14}/></button></div></div></div>})}</div><div className="cart-summary"><div><span>Subtotal</span><b>{money(subtotal)}</b></div><small>Delivery charges, if applicable, are not included.</small><button className="primary-button full" onClick={()=>{setCartOpen(false);setCheckoutOpen(true)}}>Proceed to checkout <ArrowRight size={17}/></button></div></>:<div className="cart-empty"><ShoppingBag/><h3>Your cart is empty</h3><button className="primary-button" onClick={()=>setCartOpen(false)}>Continue shopping</button></div>}</aside></div>}
 {checkoutOpen&&<div className="overlay"><section className="modal"><div className="drawer-head"><h2>Checkout</h2><button className="icon-button" onClick={()=>setCheckoutOpen(false)}><X/></button></div><div className="checkout-total"><span>Order total</span><b>{money(subtotal)}</b></div><form onSubmit={placeOrder} className="checkout-form"><label>Full name<input required value={form.name} onChange={e=>setForm({...form,name:e.target.value})}/></label><div className="form-row"><label>Email<input type="email" required value={form.email} onChange={e=>setForm({...form,email:e.target.value})}/></label><label>Contact number<input required value={form.phone} onChange={e=>setForm({...form,phone:e.target.value})}/></label></div><label>Delivery address<textarea required rows="3" value={form.address} onChange={e=>setForm({...form,address:e.target.value})}/></label><label>Payment method<select value={form.payment} onChange={e=>setForm({...form,payment:e.target.value})}><option>Cash on delivery (simulation)</option><option>Card payment (simulation)</option><option>Instant EFT (simulation)</option></select></label><p className="simulation-note">Demo payment selection only. No payment will be collected.</p>{checkoutError&&<p className="checkout-error" role="alert">{checkoutError}</p>}<button className="primary-button full" type="submit" disabled={submitting}>{submitting?'Submitting order…':'Place order'} <ArrowRight size={17}/></button></form></section></div>}
 {confirmation&&<div className="overlay"><section className="modal confirmation"><div className="success-icon"><CheckCircle2 size={34}/></div><span className="section-kicker">ORDER CONFIRMED</span><h2>Thank you, {confirmation.customer.name.split(' ')[0]}.</h2><p>Your demonstration order has been placed.</p><div className="order-reference"><span>ORDER REFERENCE</span><b>{confirmation.number}</b></div><div className="order-items">{confirmation.items.map(i=><div key={i.productId}><span>{i.product.name} × {i.quantity}</span><b>{money(i.product.price*i.quantity)}</b></div>)}</div><div className="confirmation-total"><span>Total</span><b>{money(confirmation.total)}</b></div><p className="simulation-note">Payment was not processed. Inventory was deducted by the server.</p><button className="primary-button full" onClick={()=>setConfirmation(null)}>Continue shopping</button></section></div>}
 </div>
}