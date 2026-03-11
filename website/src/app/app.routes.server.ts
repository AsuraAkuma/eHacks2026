import { RenderMode, ServerRoute } from '@angular/ssr';

export const serverRoutes: ServerRoute[] = [
  // Serve dynamic routes (like joinTeam/:inviteCode) via SSR at request time
  {
    path: '**',
    renderMode: RenderMode.Client
  }
];
