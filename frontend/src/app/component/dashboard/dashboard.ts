import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BaseChartDirective } from 'ng2-charts';
import { ChartOptions, Chart, registerables } from 'chart.js';
import { HospitalizationService } from '../../service/hospitalization/hospitalization';

Chart.register(...registerables);

interface DepartmentStat {
  departmentName: string;
  count: number;
}

interface CauseStat {
  reason: string;
  count: number;
}

interface DashboardStats {
  totalAdmissions: number;
  activePatients: number;
  dischargedPatients: number;
  averageStayDays: number;
  frequentCauses: CauseStat[];
  patientsByDepartment: DepartmentStat[];
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, BaseChartDirective],
  templateUrl: './dashboard.html',
  styleUrls: ['./dashboard.css']
})
export class Dashboard implements OnInit {

  stats: DashboardStats = {
    totalAdmissions: 0,
    activePatients: 0,
    dischargedPatients: 0,
    averageStayDays: 0,
    frequentCauses: [],
    patientsByDepartment: []
  };

  isLoading: boolean = true;

  // 🎨 Palette de couleurs médicales douces et modernes
  private medicalColors = ['#4A90E2', '#50E3C2', '#F5A623', '#B8E986', '#9013FE'];

  // ================= CONFIGURATION BAR CHART =================
  public barChartOptions: any = {
    responsive: true,
    maintainAspectRatio: false,
    scales: {
      x: { grid: { display: false } }, // Retire la grille verticale
      y: { grid: { color: '#e9ecef', borderDash: [5, 5] } } // Grille horizontale discrète
    },
    plugins: { legend: { display: false } }
  };
  public barChartLabels: string[] = [];
  public barChartDatasets: any[] = [
    {
      data: [],
      label: 'Total Patients',
      backgroundColor: '#4A90E2', // Bleu clinique pur
      hoverBackgroundColor: '#357ABD',
      borderRadius: 6, // Arrondit le haut des barres
      barPercentage: 0.6 // Affine les barres
    }
  ];

  // ================= CONFIGURATION DOUGHNUT CHART =================
  public doughnutChartOptions: any = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { position: 'bottom' }
    }
  };
  public doughnutChartLabels: string[] = [];
  public doughnutChartDatasets: any[] = [
    {
      data: [],
      backgroundColor: this.medicalColors,
      borderWidth: 0, // Enlève les bordures pour un effet plat et moderne
      hoverOffset: 4
    }
  ];

  constructor(
    private hospitalizationService: HospitalizationService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.hospitalizationService.getStatistics().subscribe({
      next: (data) => {
        if (data) {
          this.stats = data;
          this.updateCharts();
        }
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Erreur lors du chargement des statistiques:', err);
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  // MÉTHODE POUR INJECTER LES DONNÉES DANS LES GRAPHIQUES
  updateCharts() {
    const top5 = this.stats.patientsByDepartment.slice(0, 5);

    const labels = top5.map(d => d.departmentName);
    const data = top5.map(d => d.count);

    this.barChartLabels = labels;
    this.barChartDatasets[0].data = data;

    this.doughnutChartLabels = labels;
    this.doughnutChartDatasets[0].data = data;
  }

  // ================= FONCTION D'EXPORTATION CSV =================
  exportReport() {
    // 1. Initialisation du contenu CSV
    let csvContent = "data:text/csv;charset=utf-8,";

    // 2. En-tête du document
    csvContent += "HOSPITALIZATION ANALYTICS REPORT\n";
    csvContent += `Generated On: ${new Date().toLocaleDateString()} at ${new Date().toLocaleTimeString()}\n\n`;

    // 3. Métriques Générales
    csvContent += "--- GENERAL METRICS ---\n";
    csvContent += "Metric,Value\n";
    csvContent += `Total Admissions,${this.stats.totalAdmissions}\n`;
    csvContent += `Active Patients,${this.stats.activePatients}\n`;
    csvContent += `Average Stay (Days),${this.stats.averageStayDays}\n`;
    csvContent += `Discharged Patients,${this.stats.dischargedPatients}\n\n`;

    // 4. Distribution par Département
    if (this.stats.patientsByDepartment && this.stats.patientsByDepartment.length > 0) {
      csvContent += "--- DEPARTMENT LOAD ---\n";
      csvContent += "Department Name,Active Patients\n";
      this.stats.patientsByDepartment.forEach((dept: any) => {
        csvContent += `"${dept.departmentName}",${dept.count}\n`;
      });
      csvContent += "\n";
    }

    // 5. Causes d'Hospitalisation fréquentes
    if (this.stats.frequentCauses && this.stats.frequentCauses.length > 0) {
      csvContent += "--- FREQUENT CAUSES ---\n";
      csvContent += "Medical Reason,Patient Count\n";
      this.stats.frequentCauses.forEach((cause: any) => {
        csvContent += `"${cause.reason}",${cause.count}\n`;
      });
    }

    // 6. Création et déclenchement du téléchargement
    const encodedUri = encodeURI(csvContent);
    const link = document.createElement("a");
    link.setAttribute("href", encodedUri);

    // Nom du fichier avec la date du jour (ex: Hospital_Report_2023-10-25.csv)
    const fileName = `Hospital_Report_${new Date().toISOString().split('T')[0]}.csv`;
    link.setAttribute("download", fileName);

    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  }
}
