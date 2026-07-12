# Render Backend Deployment - Environment Variables

**Date**: 12 July 2026  
**Target**: Render Free Tier  
**Database**: Neon PostgreSQL

## Backend Environment Variables for Render

Copy and paste these into Render Web Service environment variables:

```
DATABASE_JDBC_URL=jdbc:postgresql://ep-dark-heart-aifxvxdo-pooler.c-4.us-east-1.aws.neon.tech/neondb?sslmode=require&channel_binding=require
DATABASE_USERNAME=neondb_owner
DATABASE_PASSWORD=npg_oX9ZBw8RPGhx
JWT_SECRET=2nu0sMysL2YZkeCiXeV39Vv7ZmcuVru01wjwx0F0Mva
VAULT_MASTER_KEY=2c66dcee987aaa0406a48c6eefdfd2682d77df7aaf8d2374557b18238b1ccabb
FRONTEND_URL=https://agent-content-ui.vercel.app
CORS_ALLOWED_ORIGINS=https://agent-content-ui.vercel.app
COOKIE_SECURE=true
```

## Render Deployment Checklist

- [ ] Push repo to GitHub (if not already done)
- [ ] Log in to Render (render.com)
- [ ] Create new **Web Service**
- [ ] Connect GitHub repo
- [ ] Set **Root Directory**: `.` (or leave empty)
- [ ] Set **Build Command**: use Dockerfile (already present)
- [ ] Set **Instance Type**: Free
- [ ] Add all env vars from above
- [ ] Deploy
- [ ] Test health: `curl https://<service-name>.onrender.com/api/health`

## Frontend Setup (Vercel)

Already pointing to: `https://agent-content-ui.vercel.app`

Ensure frontend env var in Vercel:
```
VITE_API_BASE_URL=https://<your-render-service>.onrender.com
```

## Security Notes

⚠️ **Important**: After successful deployment and testing,
- Rotate `JWT_SECRET`
- Rotate `DATABASE_PASSWORD` in Neon console
- Never commit these vars to git

## Your Render Service Details (Update after deploy)

Once Render creates your service, update these:

- **Render Service URL**: `https://<RENDER_SERVICE_NAME>.onrender.com`
- **Health Check**: Confirm at `/api/health`
