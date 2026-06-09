.code32
.global _start

.data
liczba1:
    .long 0x00000001, 0x00000002, 0x00000003, 0x00000001
liczba2:
    .long 0x00000001, 0x00000001, 0x00000003, 0x00000001

len = (.-liczba2)/4

wynik:
    .space 20

.text
_start:

mov $0, %edi
mov $len, %ecx

clc

dodawanie:
    mov liczba1(,%edi,4), %eax
    adc liczba2(,%edi,4), %eax

    mov %eax, wynik(,%edi,4)
    push %eax

    inc %edi
    dec %ecx
    jnz dodawanie

# przeniesienie
mov $0, %eax
jnc no_carry
mov $1, %eax

no_carry:
    mov %eax, wynik(,%edi,4)
    push %eax

# exit
mov $1, %eax
mov $0, %ebx
int $0x80
