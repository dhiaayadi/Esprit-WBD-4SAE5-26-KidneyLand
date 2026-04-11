import { Component, OnInit, OnDestroy, ChangeDetectorRef, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { BaseChartDirective } from 'ng2-charts';
import { ChartOptions, Chart, registerables } from 'chart.js';
import { ClinicalMonitoringService, VitalSign, ClinicalObservation, ClinicalAlert } from '../../service/clinical-monitoring/clinical-monitoring';
// @ts-ignore
import Swal from 'sweetalert2';
import { HospitalizationService } from '../../service/hospitalization/hospitalization';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { NotificationsBellComponent } from '../notification/notification';

// 🌟 FIX IMPORT APEXCHARTS
declare var ApexCharts: any;
Chart.register(...registerables);

@Component({
  selector: 'app-clinical-monitoring',
  standalone: true,
  imports: [CommonModule, FormsModule, BaseChartDirective, NotificationsBellComponent],
  templateUrl: './clinical-monitoring.html',
  styleUrls: ['./clinical-monitoring.css']
})
export class ClinicalMonitoringComponent implements OnInit, OnDestroy, AfterViewInit {
  hospitalizationId!: string;
  hospitalizationDetails: any = null;

  vitals: VitalSign[] = [];
  latestVitals: any = null;
  observations: ClinicalObservation[] = [];
  alerts: ClinicalAlert[] = [];

  newVital: VitalSign = { hospitalizationId: '', patientId: '', temperature: 37.0, systolicPressure: 120, diastolicPressure: 80, heartRate: 75, oxygenLevel: 98 };
  newObservation: ClinicalObservation = { hospitalizationId: '', userId: 'DOC-001', observationText: '', observationType: 'DOCTOR_NOTE' };

  isLoading = true;
  isConnected: boolean = false;
  private stompClient: Client | null = null;

  hrChart: any;
  tempChart: any;
  bpChart: any;
  spo2Chart: any;

  get previousVitals(): any {
    if (this.vitals && this.vitals.length > 1) {
      return this.vitals[this.vitals.length - 2];
    }
    return null;
  }

  public vitalsChartOptions: ChartOptions<'line'> = { responsive: true, maintainAspectRatio: false };
  public vitalsChartLabels: string[] = [];
  public vitalsChartDatasets: any[] = [
    { data: [], label: 'Heart Rate (bpm)', borderColor: '#ff9b44', backgroundColor: 'rgba(255, 155, 68, 0.2)', fill: true, tension: 0.4 },
    { data: [], label: 'Temperature (°C)', borderColor: '#fc6075', fill: false, tension: 0.4 },
    { data: [], label: 'SpO2 Oxygen (%)', borderColor: '#00d0f1', fill: false, tension: 0.4 }
  ];

  constructor(
    private route: ActivatedRoute,
    private clinicalService: ClinicalMonitoringService,
    private hospitalizationService: HospitalizationService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.hospitalizationId = this.route.snapshot.paramMap.get('id') || '';
    this.newVital.hospitalizationId = this.hospitalizationId;
    this.newObservation.hospitalizationId = this.hospitalizationId;

    this.loadAllData();
    this.connectToWebSocket();
  }

  ngAfterViewInit() {
    if (!this.isLoading && this.vitals && this.vitals.length > 0) {
      this.renderMiniCharts();
    }
  }

  connectToWebSocket() {
    const serverUrl = 'http://localhost:8082/ws-monitoring';

    this.stompClient = new Client({
      webSocketFactory: () => new SockJS(serverUrl),
      reconnectDelay: 5000,
      debug: (msg: string) => console.log('STOMP: ', msg),
    });

    this.stompClient.onConnect = (frame) => {
      this.isConnected = true;
      this.cdr.detectChanges();

      this.stompClient?.subscribe(`/topic/vitals/${this.hospitalizationId}`, (message) => {
        if (message.body) {
          const incomingData = JSON.parse(message.body);

          const liveVital = {
            hospitalizationId: this.hospitalizationId,
            patientId: this.hospitalizationDetails?.patientId || '',
            heartRate: incomingData.heartRate,
            temperature: incomingData.temperature,
            systolicPressure: incomingData.systolicPressure,
            diastolicPressure: incomingData.diastolicPressure,
            oxygenLevel: incomingData.oxygenLevel,
            recordedAt: new Date().toISOString()
          };

          this.latestVitals = liveVital;
          this.vitals.push(liveVital as any);

          if (this.vitals.length > 20) this.vitals.shift();

          this.updateCharts();
          this.cdr.detectChanges();
        }
      });

      this.stompClient?.publish({
        destination: '/app/start-monitoring',
        body: this.hospitalizationId
      });
    };

    this.stompClient.onStompError = (frame) => {
      console.error('Erreur WebSocket:', frame.headers['message']);
      this.isConnected = false;
      this.cdr.detectChanges();
    };

    this.stompClient.activate();
  }

  ngOnDestroy(): void {
    // 1. On coupe la connexion WebSocket
    if (this.stompClient) {
      this.stompClient.deactivate();
    }

    // 🌟 2. LA CORRECTION ICI : On détruit les graphiques en quittant la page
    if (this.hrChart) this.hrChart.destroy();
    if (this.tempChart) this.tempChart.destroy();
    if (this.bpChart) this.bpChart.destroy();
    if (this.spo2Chart) this.spo2Chart.destroy();
  }

  loadAllData() {
    this.isLoading = true;
    this.hospitalizationService.getHospitalizationById(this.hospitalizationId).subscribe({
      next: (hospData) => {
        this.hospitalizationDetails = hospData;
        if (hospData && hospData.patientId) this.newVital.patientId = hospData.patientId;
        this.loadClinicalData();
      },
      error: (err) => { console.error(err); this.loadClinicalData(); }
    });
  }

  loadClinicalData() {
    // 1. On récupère les constantes
    this.clinicalService.getVitalsByHospitalization(this.hospitalizationId).subscribe(data => {
      this.vitals = data;
      if (this.vitals.length > 0) {
        this.latestVitals = this.vitals[this.vitals.length - 1];
      }

      // LA CORRECTION ÉTAIT ICI : Ces lignes doivent s'exécuter APRÈS la réception des données
      setTimeout(() => {
        this.isLoading = false;
        this.cdr.detectChanges(); // Angular enlève le spinner
        if (this.vitals.length > 0) {
          this.updateCharts();
        }
      }, 500);
    });

    // 2. On récupère le reste
    this.clinicalService.getObservationsByHospitalization(this.hospitalizationId).subscribe(data => this.observations = data);
    this.loadAlerts();
  }

  loadAlerts() {
    this.clinicalService.getActiveAlerts().subscribe(data => {
      this.alerts = data.filter(a => a.hospitalizationId === this.hospitalizationId);
    });
  }

  updateCharts() {
    const sortedVitals = [...this.vitals].sort((a, b) => new Date(a.recordedAt!).getTime() - new Date(b.recordedAt!).getTime());
    this.vitalsChartLabels = sortedVitals.map(v => new Date(v.recordedAt!).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit', second:'2-digit'}));

    this.vitalsChartDatasets[0].data = sortedVitals.map(v => v.heartRate);
    this.vitalsChartDatasets[1].data = sortedVitals.map(v => v.temperature);
    this.vitalsChartDatasets[2].data = sortedVitals.map((v: any) => v.oxygenLevel || null);

    this.vitalsChartDatasets = [...this.vitalsChartDatasets];

    this.renderMiniCharts();
  }

  renderMiniCharts() {
    setTimeout(() => {
      const hrData = this.vitals.map(v => v.heartRate);
      const tempData = this.vitals.map(v => v.temperature);
      const sysData = this.vitals.map(v => v.systolicPressure);
      const spo2Data = this.vitals.map((v: any) => v.oxygenLevel);

      const timeLabels = this.vitals.map(v => {
        const date = new Date(v.recordedAt!);
        return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
      });

      const commonOptions = {
        chart: { type: 'area', height: 150, toolbar: { show: false }, sparkline: { enabled: false } },
        dataLabels: { enabled: false },
        stroke: { curve: 'smooth', width: 2 },
        fill: { opacity: 0.2 },
        xaxis: { categories: timeLabels, labels: { style: { colors: '#8E8E8E', fontSize: '10px' } }, tickAmount: 5 },
        yaxis: { labels: { style: { colors: '#8E8E8E', fontSize: '10px' }, formatter: function (val: number) { return val ? val.toFixed(0) : ''; } } },
        tooltip: { x: { show: true } }
      };

      // 🌟 PROTECTION ANTI-NaN ICI : clientWidth > 0
      const hrDiv = document.querySelector("#evol-heart-rate");
      if (hrDiv && hrDiv.clientWidth > 0) {
        if (this.hrChart) this.hrChart.destroy();
        this.hrChart = new ApexCharts(hrDiv, { ...commonOptions, series: [{ name: 'HR', data: hrData }], colors: ['#f62d51'] });
        this.hrChart.render();
      }

      const tempDiv = document.querySelector("#evol-temperature");
      if (tempDiv && tempDiv.clientWidth > 0) {
        if (this.tempChart) this.tempChart.destroy();
        this.tempChart = new ApexCharts(tempDiv, {
          ...commonOptions, series: [{ name: 'Temp', data: tempData }], colors: ['#ffbc34'],
          yaxis: { ...commonOptions.yaxis, labels: { formatter: (val: number) => val ? val.toFixed(1) : '' } }
        });
        this.tempChart.render();
      }

      const bpDiv = document.querySelector("#evol-pressure");
      if (bpDiv && bpDiv.clientWidth > 0) {
        if (this.bpChart) this.bpChart.destroy();
        this.bpChart = new ApexCharts(bpDiv, { ...commonOptions, series: [{ name: 'Systolic', data: sysData }], colors: ['#398bf7'] });
        this.bpChart.render();
      }

      const spo2Div = document.querySelector("#evol-oxygen");
      if (spo2Div && spo2Div.clientWidth > 0) {
        if (this.spo2Chart) this.spo2Chart.destroy();
        this.spo2Chart = new ApexCharts(spo2Div, { ...commonOptions, series: [{ name: 'SpO2', data: spo2Data }], colors: ['#00c292'] });
        this.spo2Chart.render();
      }
    }, 100);
  }

  submitVitals() {
    Swal.fire({
      title: 'Record Vital Signs?',
      html: `You are about to save:<br><b>HR:</b> ${this.newVital.heartRate} bpm | <b>SpO2:</b> ${this.newVital.oxygenLevel} %<br><b>Temp:</b> ${this.newVital.temperature} °C <br><b>BP:</b> ${this.newVital.systolicPressure}/${this.newVital.diastolicPressure} mmHg`,
      icon: 'question',
      showCancelButton: true,
      confirmButtonColor: '#00d0f1',
      cancelButtonColor: '#757575',
      confirmButtonText: 'Yes, Save Vitals'
    }).then((result: { isConfirmed: any; }) => {
      if (result.isConfirmed) {
        this.clinicalService.recordVitals(this.newVital).subscribe({
          next: () => {
            Swal.fire({ title: 'Saved!', text: 'Patient vital signs have been successfully recorded.', icon: 'success', timer: 2000, showConfirmButton: false });
            this.loadClinicalData();

            this.newVital = {
              hospitalizationId: this.hospitalizationId,
              patientId: this.newVital.patientId,
              temperature: 37.0,
              systolicPressure: 120,
              diastolicPressure: 80,
              heartRate: 75,
              oxygenLevel: 98
            };
          },
          error: (err) => { Swal.fire('Error!', 'An error occurred while saving the vitals.', 'error'); console.error(err); }
        });
      }
    });
  }

  submitObservation() {
    if (!this.newObservation.observationText.trim()) return;
    Swal.fire({
      title: 'Add Clinical Note?',
      text: "This observation will be permanently added to the patient's record.",
      icon: 'info',
      showCancelButton: true,
      confirmButtonColor: '#2e37a4',
      cancelButtonColor: '#757575',
      confirmButtonText: 'Yes, Add Note'
    }).then((result: { isConfirmed: any; }) => {
      if (result.isConfirmed) {
        this.clinicalService.addObservation(this.newObservation).subscribe({
          next: () => {
            Swal.fire({ toast: true, position: 'top-end', icon: 'success', title: 'Note added successfully', showConfirmButton: false, timer: 2000 });
            this.newObservation.observationText = '';
            this.loadClinicalData();
          },
          error: (err) => { Swal.fire('Error!', 'Could not add the observation.', 'error'); console.error(err); }
        });
      }
    });
  }

  acknowledgeAlert(alertId: string) {
    this.clinicalService.acknowledgeAlert(alertId).subscribe(() => {
      this.loadAlerts();
    });
  }
}
