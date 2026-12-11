def dfs(t,prev,cur):
    global found,ans
    path.append(cur)
    used[cur]=True
    if t==T-1:
        found+=1
        ans="".join(grid[i] for i in path)
    else:
        for nxt in go[t][prev,cur]:
            if not used[nxt]:
                dfs(t+1,cur,nxt)
                if found>1:
                    break
    path.pop()
    used[cur]=False
import sys
data=iter(sys.stdin.read().split())
n,m=int(next(data)),int(next(data))
size=n*m
grid=[next(data) for i in range(size)]
T,k=int(next(data)),int(next(data))
cover=[[0]*size for i in range(T)]
for i in range(k):
    t,r1,c1,r2,c2=[int(next(data)) for j in range(5)]
    last=t+1 if (r2-r1+1)*(c2-c1+1)>4 else t
    for time in range(t-1,min(last,T)):
        for r in range(r1-1,r2):
            for c in range(c1-1,c2):
                cover[time][r*m+c]+=1
adj=[]
for i in range(size):
    r,c=divmod(i,m)
    adj.append([x*m+y for x,y in ((r-1,c),(r+1,c),(r,c-1),(r,c+1)) if 0<=x<n and 0<=y<m])
found=0
ans=""
if T<=size:
    go=[{} for i in range(T)]
    for t in range(T-1,-1,-1):
        for cur in range(size):
            if cover[t][cur]<2:
                for prev in (adj[cur] if t else [-1]):
                    if t==T-1:
                        go[t][prev,cur]=[]
                    else:
                        moves=[x for x in adj[cur] if x!=prev and (cur,x) in go[t+1]]
                        if moves:
                            go[t][prev,cur]=moves
    used=[False]*size
    path=[]
    for prev,start in go[0]:
        dfs(0,prev,start)
        if found>1:
            break
print(ans if found==1 else "Impossible",end="")