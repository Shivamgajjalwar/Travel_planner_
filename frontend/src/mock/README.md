# Frontend data boundary

Real backend integrations currently exist only for:
- Authentication / password recovery
- User profile
- Trips / My Trips

All other travel modules and their dashboard content use frontend mock/demo data until matching backend modules are implemented.

When a backend module is completed, replace its mock source with a file under `src/api/` and keep authenticated requests in the shared API client.
