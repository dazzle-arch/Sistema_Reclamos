import { Component, signal, OnDestroy, OnInit } from '@angular/core';
import { Subscription, catchError, of, switchMap, timer } from 'rxjs';
import { NotificacionService } from '../../../core/services/notificacion';
import { NotificacionEstadoService } from '../../../core/services/notificacion-estado';
import { Notificaciones } from '../../../features/admin/notificaciones/notificaciones';

@Component({
  imports: [Notificaciones],
  selector: 'app-campana-notificaciones',
  styleUrl: './campana-notificaciones.css',
  templateUrl: './campana-notificaciones.html',
})
export class CampanaNotificaciones implements OnInit {
  abierto = signal(false);
  private sub?: Subscription;

  constructor(
    private notificacionService: NotificacionService,
    public estado: NotificacionEstadoService
  ) {}

  ngOnInit(): void {
    this.sub = timer(0, 30000).pipe(
      switchMap(() => this.notificacionService.contarNoLeidas()
        .pipe(catchError(() => of({ cantidad: 0 }))))
    ).subscribe(r => this.estado.noLeidas.set(r.cantidad));
  }

  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }
}