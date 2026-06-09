.code32
.global _start

.data
a: .float 2.5
b: .float 4.5
zero: .float 0.0


res: .float 0.0
cw: .word 0

.text
_start:

flds a
flds b
faddp

fstps res

fstcw cw
mov cw, %ax

and $0xFCFF, %ax	#PC 0000 single, 0200 double, 0300 rozszerzony
or $0x0000, %ax

and $0xF3FF, %ax	#RC najblizszy 0000, w dol 0400, do gory 0800, do zera 0C00
or $0x0800, %ax

mov %ax, cw
fldcw cw

fldz
fldz
fdivp


mov $1, %eax
mov $0, %ebx
int $0x80
