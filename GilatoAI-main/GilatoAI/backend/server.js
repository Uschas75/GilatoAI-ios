import express from 'express';
import helmet from 'helmet';
import cors from 'cors';
import rateLimit from 'express-rate-limit';
import { WebSocketServer, WebSocket } from 'ws';

const app=express();
app.disable('x-powered-by');
app.use(helmet({crossOriginResourcePolicy:{policy:'cross-origin'}}));
app.use(cors({origin:true}));
app.use(express.json({limit:'8kb'}));
app.use(rateLimit({windowMs:60_000,limit:30,standardHeaders:'draft-7',legacyHeaders:false}));
const port=Number(process.env.PORT||3000);
app.get('/health',(_req,res)=>res.json({ok:true,service:'GilatoAI Gemini Live backend'}));
const server=app.listen(port,'0.0.0.0',()=>console.log(`GilatoAI Gemini backend listening on ${port}`));
const wss=new WebSocketServer({noServer:true,maxPayload:1024*1024});
server.on('upgrade',(req,socket,head)=>{
 const pathname=new URL(req.url,'http://localhost').pathname;
 if(pathname!=='/live'){socket.destroy();return}
 wss.handleUpgrade(req,socket,head,ws=>wss.emit('connection',ws,req));
});
wss.on('connection',(client)=>{
 let upstream=null,authed=false,setupSent=false;
 const send=(obj)=>{if(client.readyState===WebSocket.OPEN)client.send(JSON.stringify(obj))};
 const fail=(message)=>send({type:'proxy_error',message});
 const timeout=setTimeout(()=>{if(!authed){fail('Authentication timed out.');client.close(1008,'Authentication timeout')}},10000);
 client.on('message',(raw)=>{
  let msg;try{msg=JSON.parse(raw.toString())}catch{fail('Invalid JSON message.');return}
  if(!authed){
   if(msg.type!=='auth'){fail('Authentication required.');client.close(1008,'Authentication required');return}
   const configured=process.env.APP_ACCESS_CODE;
   if(configured && msg.accessCode!==configured){fail('Access code is incorrect.');client.close(1008,'Access denied');return}
   if(!process.env.GEMINI_API_KEY){fail('Render is missing GEMINI_API_KEY. Add it in Render environment variables.');client.close(1011,'Missing API key');return}
   authed=true;clearTimeout(timeout);
   const endpoint='wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent?key='+encodeURIComponent(process.env.GEMINI_API_KEY);
   upstream=new WebSocket(endpoint,{perMessageDeflate:false});
   upstream.on('open',()=>send({type:'ready'}));
   upstream.on('message',data=>{if(client.readyState===WebSocket.OPEN)client.send(data.toString())});
   upstream.on('error',error=>{console.error('Gemini WebSocket error:',error.message);fail('Gemini connection failed. Check the API key, model availability, and Google AI Studio project.');});
   upstream.on('close',(code,reason)=>{if(client.readyState===WebSocket.OPEN){fail(`Gemini closed the session (${code}): ${reason.toString()}`);client.close(1011,'Gemini session closed')}});
   return;
  }
  if(!upstream||upstream.readyState!==WebSocket.OPEN){fail('Gemini connection is not ready yet.');return}
  if(msg.setup){if(setupSent){fail('Session setup was already sent.');return}setupSent=true;}
  upstream.send(JSON.stringify(msg));
 });
 client.on('close',()=>{clearTimeout(timeout);if(upstream&&upstream.readyState<2)upstream.close()});
 client.on('error',error=>console.error('Client WebSocket error:',error.message));
});
