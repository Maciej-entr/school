#include <stdio.h>
#include <stdlib.h>
#include <time.h>

#define SIZE 100000000 // 100 milionów elementów
#define REPEATS 100     // 100 powtórzeń

// Funkcja FPU 
void calculatePressure_FPU(const float* h, float* p, float rho, float g, size_t size) {
    	float coeff = rho * g; // Stała (stała i nie stoi)
   
  for (size_t i = 0; i < size; ++i) {
        __asm__ __volatile__ (
            "flds %1\n\t"   
            "fmuls %2\n\t"  // Pomnóż 
            "fstps %0\n\t"  // Zapisz wynik 
            : "=m" (p[i])   
            : "m" (h[i]),   
              "m" (coeff)   
            : "st"          
        );
    }
}

int main() {
    printf("Alokacja pamieci dla %d ... 0000000000000000000 itd elementow...\n", SIZE);

 static float h_arr[SIZE];
    static float p_FPU[SIZE];

    // dane
    	float rho = 1000.0f;
    float g = 9.81f;
    for (size_t i = 0; i < SIZE; ++i) {
        h_arr[i] = 1.0f + (i % 200) * 0.25f;
    }

    printf("Rozpoczecie pomiarow (za duzo powtorzen)...\n");
    
    
    
    
    
    
    
    
    
    double totalTimeFPU = 0.0;
   
  for (int k = 0; k < REPEATS; ++k) {
        struct timespec start, end;
        clock_gettime(CLOCK_MONOTONIC, &start);
        
        calculatePressure_FPU(h_arr, p_FPU, rho, g, SIZE);
        
        clock_gettime(CLOCK_MONOTONIC, &end);
        
        
        // Obliczenie czasu 
        
        	double time_ms = (end.tv_sec - start.tv_sec) * 1000.0 + (end.tv_nsec - start.tv_nsec) / 1000000.0;
        totalTimeFPU += time_ms;
    }

    double avgFPU = totalTimeFPU / REPEATS;
    printf("Sredni czas wykonania: %.2f ms\n\n", avgFPU);

    // Zapis do CSV
  printf("Zapisywanie wynikow do 'wyniki_lab6.csv'...\n");
    FILE *csv = fopen("wyniki_lab6.csv", "w");
    if (csv != NULL) {
        fprintf(csv, "METRYKA;Wartosc\n");
        fprintf(csv, "Metoda obliczen;FPU Skalarny ASM \n");
        fprintf(csv, "Sredni czas (ms);%.4f\n\n", avgFPU);
        
        fprintf(csv, "INDEKS;GLEBOKOSC h (m);CISNIENIE P (Pa)\n");
   for (size_t i = 0; i < 20; ++i) {
            fprintf(csv, "%zu;%.2f;%.2f\n", i, h_arr[i], p_FPU[i]);
        }
        fclose(csv);
        printf("Plik 'wyniki_lab6.csv' ja stowrzyc ja isc na przerwa.\n");
    } else
    {
        fprintf(stderr, "Blad! kali nie wie co zrobic, kali pic\n");
    }

    
    
    return 0;
}


